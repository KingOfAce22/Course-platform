
package com.courseplatform.course_platform_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactRequest(

        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Please provide a valid email address")
        @Size(max = 254, message = "Email is too long")
        String email,

        @NotBlank(message = "Subject is required")
        @Size(max = 100, message = "Subject cannot exceed 100 characters")
        String subject,

        @NotBlank(message = "Message is required")
        @Size(min = 10, max = 3000, message = "Message must be between 10 and 3000 characters")
        String message

) {}
