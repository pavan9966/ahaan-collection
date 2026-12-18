package com.ahaancollection.repository;

import com.ahaancollection.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderNumber(String orderNumber);
    Optional<Order> findByIdempotencyKey(String idempotencyKey);
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Order> findByStatusOrderByCreatedAtDesc(String status);
    List<Order> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);
    long countByUserIdAndStatusNot(Long userId, String status);
    List<Order> findByLoyaltyPointsCreditedFalseAndLoyaltyPointsEarnedGreaterThan(int minPoints);
    List<Order> findByUserIdAndLoyaltyPointsCreditedFalseAndLoyaltyPointsEarnedGreaterThan(Long userId, int minPoints);
}
