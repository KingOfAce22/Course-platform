package com.courseplatform.course_platform_backend.service;

import com.courseplatform.course_platform_backend.dto.CreateOrderResponse;
import com.courseplatform.course_platform_backend.dto.PurchaseHistoryResponse;
import com.courseplatform.course_platform_backend.dto.PurchasedCourseResponse;
import com.courseplatform.course_platform_backend.dto.VerifyPaymentRequest;
import com.courseplatform.course_platform_backend.entity.Course;
import com.courseplatform.course_platform_backend.entity.PaymentOrder;
import com.courseplatform.course_platform_backend.entity.Purchase;
import com.courseplatform.course_platform_backend.entity.User;
import com.courseplatform.course_platform_backend.repository.CourseRepository;
import com.courseplatform.course_platform_backend.repository.PaymentOrderRepository;
import com.courseplatform.course_platform_backend.repository.PurchaseRepository;
import com.courseplatform.course_platform_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PurchaseService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final PaymentOrderRepository paymentOrderRepository;
    private final PurchaseRepository purchaseRepository;
    private final RazorpayService razorpayService;
    private final Path uploadPath;

    public PurchaseService(
            UserRepository userRepository,
            CourseRepository courseRepository,
            PaymentOrderRepository paymentOrderRepository,
            PurchaseRepository purchaseRepository,
            RazorpayService razorpayService,
            @Value("${app.file.upload-dir}") String uploadDir) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.paymentOrderRepository = paymentOrderRepository;
        this.purchaseRepository = purchaseRepository;
        this.razorpayService = razorpayService;
        this.uploadPath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();
    }

    @Transactional
    public CreateOrderResponse createOrder(
            String email, Long courseId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Course not found"));

        if (purchaseRepository.existsByUser_IdAndCourse_Id(
                user.getId(), courseId)) {
            throw new IllegalStateException(
                    "You have already purchased this course");
        }

        BigDecimal price = course.getPrice();
        long amountInPaise;
        try {
            amountInPaise = price.movePointRight(2).longValueExact();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(
                    "Course price must have at most two decimal places");
        }

        if (amountInPaise <= 0) {
            throw new IllegalArgumentException(
                    "Course price must be greater than zero");
        }

        String receipt = "course_" + courseId + "_" + UUID.randomUUID();

        Map<String, Object> razorpayOrder =
                razorpayService.createOrder(amountInPaise, receipt);

        String orderId = String.valueOf(razorpayOrder.get("id"));

        PaymentOrder paymentOrder = new PaymentOrder(
                user, course, orderId, amountInPaise);
        paymentOrderRepository.save(paymentOrder);

        return new CreateOrderResponse(
                orderId,
                amountInPaise,
                "INR",
                razorpayService.getKeyId(),
                course.getId(),
                course.getTitle()
        );
    }

    @Transactional
    public String verifyPayment(
            String email, VerifyPaymentRequest request) {

        PaymentOrder paymentOrder = paymentOrderRepository
                .findByRazorpayOrderId(request.razorpayOrderId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Payment order not found"));

        if (!paymentOrder.getUser().getEmail().equals(email)) {
            throw new SecurityException(
                    "This payment order does not belong to you");
        }

        if ("PAID".equals(paymentOrder.getStatus())) {
            return "Payment already verified";
        }

        boolean signatureValid = razorpayService.verifySignature(
                request.razorpayOrderId(),
                request.razorpayPaymentId(),
                request.razorpaySignature());

        if (!signatureValid) {
            throw new SecurityException(
                    "Invalid payment signature");
        }

        Map<String, Object> payment = razorpayService.fetchPayment(
                request.razorpayPaymentId());

        String paymentOrderId = String.valueOf(payment.get("order_id"));
        String paymentStatus = String.valueOf(payment.get("status"));
        String currency = String.valueOf(payment.get("currency"));
        long paidAmount = ((Number) payment.get("amount")).longValue();

        if (!request.razorpayOrderId().equals(paymentOrderId)
                || !"captured".equalsIgnoreCase(paymentStatus)
                || !"INR".equalsIgnoreCase(currency)
                || paidAmount != paymentOrder.getAmountInPaise()) {
            throw new IllegalStateException(
                    "Payment is not captured or does not match the order");
        }

        paymentOrder.setRazorpayPaymentId(
                request.razorpayPaymentId());
        paymentOrder.setStatus("PAID");

        if (!purchaseRepository.existsByUser_IdAndCourse_Id(
                paymentOrder.getUser().getId(),
                paymentOrder.getCourse().getId())) {
            purchaseRepository.save(new Purchase(
                    paymentOrder.getUser(),
                    paymentOrder.getCourse()));
        }

        return "Payment verified and course purchased successfully";
    }

    @Transactional(readOnly = true)
    public List<PurchasedCourseResponse> getMyCourses(String email) {
        return purchaseRepository
                .findAllByUser_EmailOrderByPurchasedAtDesc(email)
                .stream()
                .map(purchase -> {
                    Course course = purchase.getCourse();
                    return new PurchasedCourseResponse(
                            course.getId(),
                            course.getTitle(),
                            course.getDescription(),
                            course.getPrice(),
                            purchase.getPurchasedAt()
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public Resource getCoursePdf(String email, Long courseId) {
        Purchase purchase = purchaseRepository
                .findByUser_EmailAndCourse_Id(email, courseId)
                .orElseThrow(() ->
                        new SecurityException(
                                "You have not purchased this course"));

        String pdfPath = purchase.getCourse().getPdfPath();
        if (pdfPath == null || pdfPath.isBlank()) {
            throw new IllegalStateException(
                    "PDF is not available for this course");
        }

        Path filePath = Paths.get(pdfPath)
                .toAbsolutePath()
                .normalize();

        if (!filePath.startsWith(uploadPath)
                || !Files.isRegularFile(filePath)
                || !Files.isReadable(filePath)) {
            throw new IllegalStateException(
                    "Course PDF file is missing or unavailable");
        }

        return new FileSystemResource(filePath);
    }

    @Transactional(readOnly = true)
    public String getPdfFileName(String email, Long courseId) {
        Purchase purchase = purchaseRepository
                .findByUser_EmailAndCourse_Id(email, courseId)
                .orElseThrow(() ->
                        new SecurityException(
                                "You have not purchased this course"));

        String fileName = purchase.getCourse().getPdfFileName();
        if (fileName == null || fileName.isBlank()) {
            return "course-" + courseId + ".pdf";
        }

        return fileName.replaceAll("[\\r\\n\"\\\\/]", "_");
    }

    @Transactional(readOnly = true)
    public List<PurchaseHistoryResponse> getPurchaseHistory(String email) {
        return paymentOrderRepository
                .findAllByUser_EmailOrderByCreatedAtDesc(email)
                .stream()
                .map(paymentOrder -> new PurchaseHistoryResponse(
                        paymentOrder.getCourse().getId(),
                        paymentOrder.getCourse().getTitle(),
                        paymentOrder.getRazorpayOrderId(),
                        paymentOrder.getRazorpayPaymentId(),
                        paymentOrder.getAmountInPaise(),
                        "INR",
                        paymentOrder.getStatus(),
                        paymentOrder.getCreatedAt()
                ))
                .toList();
    }
}