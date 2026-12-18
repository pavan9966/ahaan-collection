package com.ahaancollection.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "shipping_rules")
public class ShippingRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 30)
    private String zone = "ALL";

    @Column(name = "min_weight_grams", nullable = false)
    private int minWeightGrams = 0;

    @Column(name = "max_weight_grams", nullable = false)
    private int maxWeightGrams = 50000;

    @Column(name = "min_order_value", nullable = false)
    private BigDecimal minOrderValue = BigDecimal.ZERO;

    @Column(name = "shipping_fee", nullable = false)
    private BigDecimal shippingFee = new BigDecimal("99.00");

    @Column(name = "free_shipping_threshold", nullable = false)
    private BigDecimal freeShippingThreshold = new BigDecimal("1999.00");

    @Column(nullable = false)
    private boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public int getMinWeightGrams() { return minWeightGrams; }
    public void setMinWeightGrams(int minWeightGrams) { this.minWeightGrams = minWeightGrams; }
    public int getMaxWeightGrams() { return maxWeightGrams; }
    public void setMaxWeightGrams(int maxWeightGrams) { this.maxWeightGrams = maxWeightGrams; }
    public BigDecimal getMinOrderValue() { return minOrderValue; }
    public void setMinOrderValue(BigDecimal minOrderValue) { this.minOrderValue = minOrderValue; }
    public BigDecimal getShippingFee() { return shippingFee; }
    public void setShippingFee(BigDecimal shippingFee) { this.shippingFee = shippingFee; }
    public BigDecimal getFreeShippingThreshold() { return freeShippingThreshold; }
    public void setFreeShippingThreshold(BigDecimal freeShippingThreshold) { this.freeShippingThreshold = freeShippingThreshold; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
