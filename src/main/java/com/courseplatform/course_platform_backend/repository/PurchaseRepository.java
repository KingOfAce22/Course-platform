package com.courseplatform.course_platform_backend.repository;

import com.courseplatform.course_platform_backend.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    boolean existsByUser_IdAndCourse_Id(Long userId, Long courseId);

    List<Purchase> findAllByUser_EmailOrderByPurchasedAtDesc(String email);

    Optional<Purchase> findByUser_EmailAndCourse_Id(
            String email, Long courseId);
}