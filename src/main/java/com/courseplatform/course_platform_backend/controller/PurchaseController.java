package com.courseplatform.course_platform_backend.controller;

import com.courseplatform.course_platform_backend.dto.CreateOrderResponse;
import com.courseplatform.course_platform_backend.dto.PurchaseHistoryResponse;
import com.courseplatform.course_platform_backend.dto.VerifyPaymentRequest;
import com.courseplatform.course_platform_backend.service.PurchaseService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import com.courseplatform.course_platform_backend.dto.PurchasedCourseResponse;

@RestController
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PostMapping("/api/payments/orders/{courseId}")
    public ResponseEntity<CreateOrderResponse> createOrder(
            @PathVariable Long courseId,
            Authentication authentication) {

        System.out.println("========== PAYMENT DEBUG ==========");
        System.out.println("Authentication: " + authentication);
        System.out.println("Authenticated: " +
                (authentication != null && authentication.isAuthenticated()));

        if (authentication != null) {
            System.out.println("Username: " + authentication.getName());
            System.out.println("Authorities: " + authentication.getAuthorities());
        }

        System.out.println("Course ID: " + courseId);
        System.out.println("===================================");


        CreateOrderResponse response = purchaseService.createOrder(
                authentication.getName(), courseId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/payments/verify")
    public ResponseEntity<String> verifyPayment(
            @Valid @RequestBody VerifyPaymentRequest request,
            Authentication authentication) {

        String response = purchaseService.verifyPayment(
                authentication.getName(), request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/my-courses")
    public ResponseEntity<List<PurchasedCourseResponse>> getMyCourses(
            Authentication authentication) {

        return ResponseEntity.ok(
                purchaseService.getMyCourses(authentication.getName()));
    }

    @GetMapping("/api/my-courses/{courseId}/pdf")
    public ResponseEntity<Resource> downloadPdf(
            @PathVariable Long courseId,
            Authentication authentication) {

        String email = authentication.getName();

        Resource resource = purchaseService.getCoursePdf(
                email, courseId);

        String fileName = purchaseService.getPdfFileName(
                email, courseId);

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(fileName, StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        disposition.toString())
                .body(resource);
    }

    @GetMapping("/api/purchase-history")
    public ResponseEntity<List<PurchaseHistoryResponse>> getPurchaseHistory(
            Authentication authentication) {

        return ResponseEntity.ok(
                purchaseService.getPurchaseHistory(
                        authentication.getName()
                )
        );
    }
}