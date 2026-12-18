package com.ahaancollection.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "variant_id", nullable = false)
    private Variant variant;

    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    @Column(nullable = false, length = 80)
    private String sku;

    @Column(nullable = false, length = 30)
    private String size;

    @Column(nullable = false, length = 60)
    private String colour;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

    @Column(name = "tax_amount", nullable = false)
    private BigDecimal taxAmount;

    @Column(name = "fall_pico_selected", nullable = false)
    private boolean fallPicoSelected = false;

    @Column(name = "petticoat_selected", nullable = false)
    private boolean petticoatSelected = false;

    @Column(name = "custom_stitching_selected", nullable = false)
    private boolean customStitchingSelected = false;

    @Column(name = "stitching_notes", length = 500)
    private String stitchingNotes;

    @Column(nullable = false)
    private boolean returnable = true;

    @Column(name = "bogo_free", nullable = false)
    private boolean bogoFree = false;

    @Transient
    private Long returnId;

    @Transient
    private String returnStatus;

    @Transient
    private String returnRefundMethod;

    @Transient
    private Integer returnQuantity;

    @Transient
    private BigDecimal refundAmount;

    @Transient
    private BigDecimal grossRefundAmount;

    @Transient
    private BigDecimal couponDeduction;

    @Transient
    private String itemStatus;

    @Transient
    public String getImageUrl() {
        if (variant == null || variant.getProduct() == null || variant.getProduct().getMedia() == null) {
            return null;
        }
        return variant.getProduct().getMedia().stream()
                .filter(m -> "IMAGE".equalsIgnoreCase(m.getMediaType()))
                .map(ProductMedia::getUrl)
                .findFirst()
                .orElse(null);
    }

    @Transient
    public String getProductSlug() {
        if (variant == null || variant.getProduct() == null) return null;
        return variant.getProduct().getSlug();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public Variant getVariant() { return variant; }
    public void setVariant(Variant variant) { this.variant = variant; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public String getColour() { return colour; }
    public void setColour(String colour) { this.colour = colour; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    public boolean isFallPicoSelected() { return fallPicoSelected; }
    public void setFallPicoSelected(boolean fallPicoSelected) { this.fallPicoSelected = fallPicoSelected; }
    public boolean isPetticoatSelected() { return petticoatSelected; }
    public void setPetticoatSelected(boolean petticoatSelected) { this.petticoatSelected = petticoatSelected; }
    public boolean isCustomStitchingSelected() { return customStitchingSelected; }
    public void setCustomStitchingSelected(boolean customStitchingSelected) { this.customStitchingSelected = customStitchingSelected; }
    public String getStitchingNotes() { return stitchingNotes; }
    public void setStitchingNotes(String stitchingNotes) { this.stitchingNotes = stitchingNotes; }
    public boolean isReturnable() { return returnable; }
    public void setReturnable(boolean returnable) { this.returnable = returnable; }
    public boolean isBogoFree() { return bogoFree; }
    public void setBogoFree(boolean bogoFree) { this.bogoFree = bogoFree; }
    public Long getReturnId() { return returnId; }
    public void setReturnId(Long returnId) { this.returnId = returnId; }
    public String getReturnStatus() { return returnStatus; }
    public void setReturnStatus(String returnStatus) { this.returnStatus = returnStatus; }
    public String getReturnRefundMethod() { return returnRefundMethod; }
    public void setReturnRefundMethod(String returnRefundMethod) { this.returnRefundMethod = returnRefundMethod; }
    public Integer getReturnQuantity() { return returnQuantity; }
    public void setReturnQuantity(Integer returnQuantity) { this.returnQuantity = returnQuantity; }
    public BigDecimal getRefundAmount() { return refundAmount; }
    public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }
    public BigDecimal getGrossRefundAmount() { return grossRefundAmount; }
    public void setGrossRefundAmount(BigDecimal grossRefundAmount) { this.grossRefundAmount = grossRefundAmount; }
    public BigDecimal getCouponDeduction() { return couponDeduction; }
    public void setCouponDeduction(BigDecimal couponDeduction) { this.couponDeduction = couponDeduction; }
    public String getItemStatus() { return itemStatus; }
    public void setItemStatus(String itemStatus) { this.itemStatus = itemStatus; }
}
