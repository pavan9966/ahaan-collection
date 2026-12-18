package com.ahaancollection.repository;

import com.ahaancollection.entity.StockAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StockAlertRepository extends JpaRepository<StockAlert, Long> {
    List<StockAlert> findByVariantIdAndNotifiedFalse(Long variantId);
}
