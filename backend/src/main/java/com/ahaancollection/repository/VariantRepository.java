package com.ahaancollection.repository;

import com.ahaancollection.entity.Variant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface VariantRepository extends JpaRepository<Variant, Long> {
    Optional<Variant> findBySku(String sku);
    List<Variant> findByProductId(Long productId);

    @Query("SELECT v FROM Variant v WHERE v.active = true AND (v.stock - v.reservedStock) <= :threshold")
    List<Variant> findLowStockVariants(int threshold);
}
