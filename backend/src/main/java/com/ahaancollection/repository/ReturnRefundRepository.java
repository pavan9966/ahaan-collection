package com.ahaancollection.repository;

import com.ahaancollection.entity.ReturnRefund;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReturnRefundRepository extends JpaRepository<ReturnRefund, Long> {
    List<ReturnRefund> findByOrderItemId(Long orderItemId);
    List<ReturnRefund> findByStatusOrderByCreatedAtDesc(String status);
}
