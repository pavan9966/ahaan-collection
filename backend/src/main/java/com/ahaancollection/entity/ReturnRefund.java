package com.ahaancollection.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "return_refunds")
public class ReturnRefund {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_item_id", nullable = false)
    private Long orderItemId;

    @Column(name = "request_type", nullable = false, length = 20)
    private String requestType = "RETURN"; // RETURN, EXCHANGE

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(name = "photo_urls_json", columnDefinition = "TEXT")
    private String photoUrlsJson;

    @Column(nullable = false, length = 50)
    private String status = "PENDING"; // PENDING, APPROVED, APPROVED_REFUNDED_TO_SOURCE, APPROVED_REFUNDED_TO_STORE_CREDIT, REJECTED

    @Column(name = "refund_amount", nullable = false)
    private BigDecimal refundAmount = BigDecimal.ZERO;

    @Column(name = "gross_amount")
    private BigDecimal grossAmount;

    @Column(name = "coupon_deduction")
    private BigDecimal couponDeduction = BigDecimal.ZERO;

    @Column(name = "refund_method", length = 40)
    private String refundMethod = "ORIGINAL_SOURCE"; // ORIGINAL_SOURCE, STORE_CREDIT

    @Column(name = "return_quantity")
    private Integer returnQuantity;

    @Column(name = "admin_notes", length = 500)
    private String adminNotes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() { this.updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderItemId() { return orderItemId; }
    public void setOrderItemId(Long orderItemId) { this.orderItemId = orderItemId; }
    public String getRequestType() { return requestType; }
    public void setRequestType(String requestType) { this.requestType = requestType; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getPhotoUrlsJson() { return photoUrlsJson; }
    public void setPhotoUrlsJson(String photoUrlsJson) { this.photoUrlsJson = photoUrlsJson; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getRefundAmount() { return refundAmount; }
    public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }
    public BigDecimal getGrossAmount() { return grossAmount; }
    public void setGrossAmount(BigDecimal grossAmount) { this.grossAmount = grossAmount; }
    public BigDecimal getCouponDeduction() { return couponDeduction; }
    public void setCouponDeduction(BigDecimal couponDeduction) { this.couponDeduction = couponDeduction; }
    public String getRefundMethod() { return refundMethod; }
    public void setRefundMethod(String refundMethod) { this.refundMethod = refundMethod; }
    public Integer getReturnQuantity() { return returnQuantity; }
    public void setReturnQuantity(Integer returnQuantity) { this.returnQuantity = returnQuantity; }
    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
