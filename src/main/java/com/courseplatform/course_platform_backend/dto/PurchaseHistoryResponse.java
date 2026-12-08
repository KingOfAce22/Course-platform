package com.courseplatform.course_platform_backend.dto;

import java.time.LocalDateTime;

public record PurchaseHistoryResponse(
        Long courseId,
        String courseTitle,
        String razorpayOrderId,
        String razorpayPaymentId,
        Long amountInPaise,
        String currency,
        String status,
        LocalDateTime createdAt
) {
}