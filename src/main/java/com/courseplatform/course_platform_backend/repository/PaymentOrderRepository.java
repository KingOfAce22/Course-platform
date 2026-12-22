
package com.courseplatform.course_platform_backend.repository;

import com.courseplatform.course_platform_backend.entity.PaymentOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentOrderRepository
        extends JpaRepository<PaymentOrder, Long> {

    Optional<PaymentOrder> findByRazorpayOrderId(String razorpayOrderId);

    List<PaymentOrder> findAllByOrderByCreatedAtDesc();

    List<PaymentOrder> findAllByUser_EmailOrderByCreatedAtDesc(String email);
}
