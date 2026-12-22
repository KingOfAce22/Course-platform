
package com.courseplatform.course_platform_backend.repository;

import com.courseplatform.course_platform_backend.entity.ContactMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactRepository
        extends JpaRepository<ContactMessage, Long> {
}
