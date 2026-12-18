package com.ahaancollection.repository;

import com.ahaancollection.entity.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {
    List<StockReservation> findByReleasedFalseAndExpiresAtBefore(LocalDateTime now);
    List<StockReservation> findByOrderIdAndReleasedFalse(Long orderId);
}
