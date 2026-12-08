package com.courseplatform.course_platform_backend.dto;

public record CreateOrderResponse(
        String orderId,
        Long amount,
        String currency,
        String keyId,
        Long courseId,
        String courseTitle
) {
}