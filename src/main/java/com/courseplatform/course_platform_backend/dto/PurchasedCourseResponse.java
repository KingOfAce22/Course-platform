package com.courseplatform.course_platform_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PurchasedCourseResponse(
        Long courseId,
        String title,
        String description,
        BigDecimal price,
        LocalDateTime purchasedAt
) {
}