
package com.courseplatform.course_platform_backend.service;

import com.courseplatform.course_platform_backend.dto.TransactionResponse;
import com.courseplatform.course_platform_backend.entity.PaymentOrder;
import com.courseplatform.course_platform_backend.repository.PaymentOrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionService {

    private final PaymentOrderRepository paymentOrderRepository;

    public TransactionService(
            PaymentOrderRepository paymentOrderRepository) {
        this.paymentOrderRepository = paymentOrderRepository;
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions() {

        return paymentOrderRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private TransactionResponse mapToResponse(PaymentOrder paymentOrder) {

        return new TransactionResponse(
                paymentOrder.getId(),
                paymentOrder.getRazorpayOrderId(),
                paymentOrder.getRazorpayPaymentId(),
                paymentOrder.getUser().getName(),
                paymentOrder.getUser().getEmail(),
                paymentOrder.getCourse().getTitle(),
                BigDecimal.valueOf(paymentOrder.getAmountInPaise())
                        .movePointLeft(2),
                "INR",
                paymentOrder.getStatus(),
                paymentOrder.getCreatedAt()
        );
    }
}
