package com.ahaancollection.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loyalty_transactions")
public class LoyaltyTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "loyalty_account_id", nullable = false)
    private Long loyaltyAccountId;

    @Column(name = "points_delta", nullable = false)
    private int pointsDelta = 0;

    @Column(name = "credit_delta", nullable = false)
    private BigDecimal creditDelta = BigDecimal.ZERO;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getLoyaltyAccountId() { return loyaltyAccountId; }
    public void setLoyaltyAccountId(Long loyaltyAccountId) { this.loyaltyAccountId = loyaltyAccountId; }
    public int getPointsDelta() { return pointsDelta; }
    public void setPointsDelta(int pointsDelta) { this.pointsDelta = pointsDelta; }
    public BigDecimal getCreditDelta() { return creditDelta; }
    public void setCreditDelta(BigDecimal creditDelta) { this.creditDelta = creditDelta; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
