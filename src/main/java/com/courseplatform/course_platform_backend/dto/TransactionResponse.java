
package com.courseplatform.course_platform_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        String orderId,
        String paymentId,
        String customerName,
        String customerEmail,
        String courseName,
        BigDecimal amount,
        String currency,
        String status,
        LocalDateTime createdAt
) {
}
