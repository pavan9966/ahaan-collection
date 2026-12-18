package com.ahaancollection.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "variants")
public class Variant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false, unique = true, length = 80)
    private String sku;

    @Column(nullable = false, length = 30)
    private String size = "FREE_SIZE";

    @Column(nullable = false, length = 60)
    private String colour;

    @Column(name = "colour_hex", length = 16)
    private String colourHex;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private int stock = 0;

    @Column(name = "reserved_stock", nullable = false)
    private int reservedStock = 0;

    @Column(name = "weight_grams", nullable = false)
    private int weightGrams = 450;

    @Column(nullable = false)
    private boolean active = true;

    public int getAvailableStock() {
        return Math.max(0, stock - reservedStock);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }
    public String getColour() { return colour; }
    public void setColour(String colour) { this.colour = colour; }
    public String getColourHex() { return colourHex; }
    public void setColourHex(String colourHex) { this.colourHex = colourHex; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public int getReservedStock() { return reservedStock; }
    public void setReservedStock(int reservedStock) { this.reservedStock = reservedStock; }
    public int getWeightGrams() { return weightGrams; }
    public void setWeightGrams(int weightGrams) { this.weightGrams = weightGrams; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
