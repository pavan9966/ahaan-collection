package com.ahaancollection.repository;

import com.ahaancollection.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    @Query("SELECT COUNT(oi) > 0 FROM OrderItem oi JOIN oi.order o WHERE o.userId = :userId AND oi.variant.product.id = :productId AND o.status IN ('DELIVERED', 'CONFIRMED', 'PACKED', 'SHIPPED', 'OUT_FOR_DELIVERY')")
    boolean hasUserPurchasedProduct(@Param("userId") Long userId, @Param("productId") Long productId);

    List<OrderItem> findByOrderId(Long orderId);
}
