package com.ahaancollection.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "cart_items")
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "variant_id", nullable = false)
    private Variant variant;

    @Column(nullable = false)
    private int quantity = 1;

    @Column(name = "unit_price_snapshot", nullable = false)
    private BigDecimal unitPriceSnapshot;

    @Column(name = "fall_pico_selected", nullable = false)
    private boolean fallPicoSelected = false;

    @Column(name = "petticoat_selected", nullable = false)
    private boolean petticoatSelected = false;

    @Column(name = "custom_stitching_selected", nullable = false)
    private boolean customStitchingSelected = false;

    @Column(name = "stitching_notes", length = 500)
    private String stitchingNotes;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Cart getCart() { return cart; }
    public void setCart(Cart cart) { this.cart = cart; }
    public Variant getVariant() { return variant; }
    public void setVariant(Variant variant) { this.variant = variant; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPriceSnapshot() { return unitPriceSnapshot; }
    public void setUnitPriceSnapshot(BigDecimal unitPriceSnapshot) { this.unitPriceSnapshot = unitPriceSnapshot; }
    public boolean isFallPicoSelected() { return fallPicoSelected; }
    public void setFallPicoSelected(boolean fallPicoSelected) { this.fallPicoSelected = fallPicoSelected; }
    public boolean isPetticoatSelected() { return petticoatSelected; }
    public void setPetticoatSelected(boolean petticoatSelected) { this.petticoatSelected = petticoatSelected; }
    public boolean isCustomStitchingSelected() { return customStitchingSelected; }
    public void setCustomStitchingSelected(boolean customStitchingSelected) { this.customStitchingSelected = customStitchingSelected; }
    public String getStitchingNotes() { return stitchingNotes; }
    public void setStitchingNotes(String stitchingNotes) { this.stitchingNotes = stitchingNotes; }
}
