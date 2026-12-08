package com.courseplatform.course_platform_backend.repository;

import com.courseplatform.course_platform_backend.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}