
package com.courseplatform.course_platform_backend.controller;

import com.courseplatform.course_platform_backend.dto.ApiResponse;
import com.courseplatform.course_platform_backend.dto.ContactRequest;
import com.courseplatform.course_platform_backend.service.ContactService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse> submitContact(
            @Valid @RequestBody ContactRequest request) {

        contactService.submitEnquiry(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse(
                        true,
                        "Your enquiry has been submitted successfully."
                ));
    }
}
