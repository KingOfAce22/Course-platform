package com.courseplatform.course_platform_backend.controller;

import com.courseplatform.course_platform_backend.dto.CourseRequest;
import com.courseplatform.course_platform_backend.dto.CourseResponse;
import com.courseplatform.course_platform_backend.entity.Course;
import com.courseplatform.course_platform_backend.repository.CourseRepository;
import com.courseplatform.course_platform_backend.service.CourseService;
import com.courseplatform.course_platform_backend.service.FileStorageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final FileStorageService fileStorageService;
    private final CourseRepository courseRepository;
    private final CourseService courseService;

    public CourseController(
            CourseService courseService,
            FileStorageService fileStorageService,
            CourseRepository courseRepository) {
        this.courseService = courseService;
        this.fileStorageService = fileStorageService;
        this.courseRepository = courseRepository;
    }

    @PostMapping
    public ResponseEntity<CourseResponse> createCourse(
            @Valid @RequestBody CourseRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.createCourse(request));
    }

    @GetMapping
    public ResponseEntity<List<CourseResponse>> getAllCourses() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> getCourseById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseResponse> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CourseRequest request
    ) {
        return ResponseEntity.ok(
                courseService.updateCourse(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/pdf")
    public ResponseEntity<String> uploadPdf(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws IOException {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Course not found"));

        String storedPath = fileStorageService.storePdf(file);

        course.setPdfPath(storedPath);
        course.setPdfFileName(file.getOriginalFilename());
        courseRepository.save(course);

        return ResponseEntity.ok("PDF uploaded successfully");
    }
}