package com.ahaancollection.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wishlists")
public class Wishlist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "added_price", nullable = false)
    private BigDecimal addedPrice;

    @Column(name = "notify_price_drop", nullable = false)
    private boolean notifyPriceDrop = true;

    @Column(name = "notify_back_in_stock", nullable = false)
    private boolean notifyBackInStock = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public BigDecimal getAddedPrice() { return addedPrice; }
    public void setAddedPrice(BigDecimal addedPrice) { this.addedPrice = addedPrice; }
    public boolean isNotifyPriceDrop() { return notifyPriceDrop; }
    public void setNotifyPriceDrop(boolean notifyPriceDrop) { this.notifyPriceDrop = notifyPriceDrop; }
    public boolean isNotifyBackInStock() { return notifyBackInStock; }
    public void setNotifyBackInStock(boolean notifyBackInStock) { this.notifyBackInStock = notifyBackInStock; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
