package com.ahaancollection.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", nullable = false, unique = true, length = 40)
    private String orderNumber;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "guest_email", length = 160)
    private String guestEmail;

    @Column(name = "guest_phone", length = 20)
    private String guestPhone;

    @Column(name = "shipping_address_json", nullable = false, columnDefinition = "TEXT")
    private String shippingAddressJson;

    @Column(name = "billing_address_json", nullable = false, columnDefinition = "TEXT")
    private String billingAddressJson;

    @Column(name = "delivery_preference", nullable = false, length = 40)
    private String deliveryPreference = "STANDARD";

    @Column(name = "gift_wrap", nullable = false)
    private boolean giftWrap = false;

    @Column(name = "gift_message", length = 300)
    private String giftMessage;

    @Column(nullable = false, length = 40)
    private String status = "PLACED"; // PLACED, CONFIRMED, PACKED, SHIPPED, OUT_FOR_DELIVERY, DELIVERED, CANCELLED, RETURN_REQUESTED, RETURNED, REFUNDED

    @Column(name = "payment_status", nullable = false, length = 30)
    private String paymentStatus = "PENDING"; // PENDING, PAID, FAILED, REFUNDED, PARTIALLY_REFUNDED

    @Column(name = "payment_method", nullable = false, length = 30)
    private String paymentMethod; // UPI, CARD, NET_BANKING, WALLET, COD, EMI

    @Column(nullable = false)
    private BigDecimal subtotal;

    @Column(name = "discount_amount", nullable = false)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "shipping_fee", nullable = false)
    private BigDecimal shippingFee = BigDecimal.ZERO;

    @Column(name = "cod_fee", nullable = false)
    private BigDecimal codFee = BigDecimal.ZERO;

    @Column(name = "addon_fee", nullable = false)
    private BigDecimal addonFee = BigDecimal.ZERO;

    @Column(name = "express_fee", nullable = false)
    private BigDecimal expressFee = BigDecimal.ZERO;

    @Column(name = "loyalty_points_used", nullable = false)
    private int loyaltyPointsUsed = 0;

    @Column(name = "loyalty_discount_amount", nullable = false)
    private BigDecimal loyaltyDiscountAmount = BigDecimal.ZERO;

    @Column(name = "store_credit_used", nullable = false)
    private BigDecimal storeCreditUsed = BigDecimal.ZERO;

    @Column(name = "cancelled_by", length = 30)
    private String cancelledBy;

    @Column(name = "gst_amount", nullable = false)
    private BigDecimal gstAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @Column(name = "coupon_code", length = 40)
    private String couponCode;

    @Column(name = "idempotency_key", unique = true, length = 120)
    private String idempotencyKey;

    @Column(name = "internal_notes", columnDefinition = "TEXT")
    private String internalNotes;

    @Column(name = "has_custom_stitching", nullable = false)
    private boolean hasCustomStitching = false;

    @Column(name = "estimated_delivery_date")
    private LocalDate estimatedDeliveryDate;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Column(name = "loyalty_points_earned", nullable = false)
    private int loyaltyPointsEarned = 0;

    @Column(name = "loyalty_points_credited", nullable = false)
    private boolean loyaltyPointsCredited = false;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() { this.updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getGuestEmail() { return guestEmail; }
    public void setGuestEmail(String guestEmail) { this.guestEmail = guestEmail; }
    public String getGuestPhone() { return guestPhone; }
    public void setGuestPhone(String guestPhone) { this.guestPhone = guestPhone; }
    public String getShippingAddressJson() { return shippingAddressJson; }
    public void setShippingAddressJson(String shippingAddressJson) { this.shippingAddressJson = shippingAddressJson; }
    public String getBillingAddressJson() { return billingAddressJson; }
    public void setBillingAddressJson(String billingAddressJson) { this.billingAddressJson = billingAddressJson; }
    public String getDeliveryPreference() { return deliveryPreference; }
    public void setDeliveryPreference(String deliveryPreference) { this.deliveryPreference = deliveryPreference; }
    public boolean isGiftWrap() { return giftWrap; }
    public void setGiftWrap(boolean giftWrap) { this.giftWrap = giftWrap; }
    public String getGiftMessage() { return giftMessage; }
    public void setGiftMessage(String giftMessage) { this.giftMessage = giftMessage; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    public BigDecimal getShippingFee() { return shippingFee; }
    public void setShippingFee(BigDecimal shippingFee) { this.shippingFee = shippingFee; }
    public BigDecimal getCodFee() { return codFee; }
    public void setCodFee(BigDecimal codFee) { this.codFee = codFee; }
    public BigDecimal getAddonFee() { return addonFee; }
    public void setAddonFee(BigDecimal addonFee) { this.addonFee = addonFee; }
    public BigDecimal getExpressFee() { return expressFee; }
    public void setExpressFee(BigDecimal expressFee) { this.expressFee = expressFee; }
    public int getLoyaltyPointsUsed() { return loyaltyPointsUsed; }
    public void setLoyaltyPointsUsed(int loyaltyPointsUsed) { this.loyaltyPointsUsed = loyaltyPointsUsed; }
    public BigDecimal getLoyaltyDiscountAmount() { return loyaltyDiscountAmount; }
    public void setLoyaltyDiscountAmount(BigDecimal loyaltyDiscountAmount) { this.loyaltyDiscountAmount = loyaltyDiscountAmount; }
    public BigDecimal getStoreCreditUsed() { return storeCreditUsed; }
    public void setStoreCreditUsed(BigDecimal storeCreditUsed) { this.storeCreditUsed = storeCreditUsed; }
    public String getCancelledBy() { return cancelledBy; }
    public void setCancelledBy(String cancelledBy) { this.cancelledBy = cancelledBy; }
    public BigDecimal getGstAmount() { return gstAmount; }
    public void setGstAmount(BigDecimal gstAmount) { this.gstAmount = gstAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public String getInternalNotes() { return internalNotes; }
    public void setInternalNotes(String internalNotes) { this.internalNotes = internalNotes; }
    public boolean isHasCustomStitching() { return hasCustomStitching; }
    public void setHasCustomStitching(boolean hasCustomStitching) { this.hasCustomStitching = hasCustomStitching; }
    public LocalDate estimatedDeliveryDate() { return estimatedDeliveryDate; }
    public LocalDate getEstimatedDeliveryDate() { return estimatedDeliveryDate; }
    public void setEstimatedDeliveryDate(LocalDate estimatedDeliveryDate) { this.estimatedDeliveryDate = estimatedDeliveryDate; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }
    public int getLoyaltyPointsEarned() { return loyaltyPointsEarned; }
    public void setLoyaltyPointsEarned(int loyaltyPointsEarned) { this.loyaltyPointsEarned = loyaltyPointsEarned; }
    public boolean isLoyaltyPointsCredited() { return loyaltyPointsCredited; }
    public void setLoyaltyPointsCredited(boolean loyaltyPointsCredited) { this.loyaltyPointsCredited = loyaltyPointsCredited; }

    @Transient
    public LocalDateTime getReturnWindowEndDate() {
        if (deliveredAt == null) return null;
        return deliveredAt.plusDays(7);
    }

    @Transient
    public String getLoyaltyPointsStatus() {
        if (loyaltyPointsCredited) return "CREDITED";
        if ("CANCELLED".equals(status) || "RETURNED".equals(status) || "REFUNDED".equals(status)) {
            return "VOIDED";
        }
        if (loyaltyPointsEarned > 0) return "PENDING";
        return "NONE";
    }

    @Transient
    private String returnStatus;

    @Transient
    private String returnRefundMethod;

    @Transient
    private BigDecimal refundedAmount = BigDecimal.ZERO;

    @Transient
    private BigDecimal pendingRefundAmount = BigDecimal.ZERO;

    @Transient
    private String couponDiscountType;

    @Transient
    private BigDecimal couponDiscountValue;

    @Transient
    private BigDecimal couponMinOrderValue;

    @Transient
    private boolean bogoOrder = false;

    @Transient
    public BigDecimal getTotalRefundedAmount() {
        return refundedAmount != null ? refundedAmount : BigDecimal.ZERO;
    }

    @Transient
    public BigDecimal getTotalReturnWindowRefundAmount() {
        BigDecimal completed = refundedAmount != null ? refundedAmount : BigDecimal.ZERO;
        BigDecimal pending = pendingRefundAmount != null ? pendingRefundAmount : BigDecimal.ZERO;
        return completed.add(pending);
    }

    @Transient
    public BigDecimal getOrderTotal() {
        return totalAmount;
    }

    @Transient
    public boolean isReturnWindowOpen() {
        if (!"DELIVERED".equals(status) && !"PARTIALLY_RETURNED".equals(status)) return false;
        LocalDateTime ref = deliveredAt != null ? deliveredAt : updatedAt;
        return ref != null && ref.plusDays(7).isAfter(LocalDateTime.now());
    }
    public String getReturnStatus() { return returnStatus; }
    public void setReturnStatus(String returnStatus) { this.returnStatus = returnStatus; }
    public String getReturnRefundMethod() { return returnRefundMethod; }
    public void setReturnRefundMethod(String returnRefundMethod) { this.returnRefundMethod = returnRefundMethod; }
    public BigDecimal getRefundedAmount() { return refundedAmount; }
    public void setRefundedAmount(BigDecimal refundedAmount) { this.refundedAmount = refundedAmount; }
    public BigDecimal getPendingRefundAmount() { return pendingRefundAmount; }
    public void setPendingRefundAmount(BigDecimal pendingRefundAmount) { this.pendingRefundAmount = pendingRefundAmount; }
    public String getCouponDiscountType() { return couponDiscountType; }
    public void setCouponDiscountType(String couponDiscountType) { this.couponDiscountType = couponDiscountType; }
    public BigDecimal getCouponDiscountValue() { return couponDiscountValue; }
    public void setCouponDiscountValue(BigDecimal couponDiscountValue) { this.couponDiscountValue = couponDiscountValue; }
    public BigDecimal getCouponMinOrderValue() { return couponMinOrderValue; }
    public void setCouponMinOrderValue(BigDecimal couponMinOrderValue) { this.couponMinOrderValue = couponMinOrderValue; }
    public boolean isBogoOrder() { return bogoOrder; }
    public void setBogoOrder(boolean bogoOrder) { this.bogoOrder = bogoOrder; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
