package com.ahaancollection.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, unique = true, length = 220)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "product_type", nullable = false, length = 20)
    private String productType = "SAREE"; // SAREE, DRESS

    @Column(length = 80)
    private String fabric;

    @Column(length = 80)
    private String occasion;

    @Column(length = 80)
    private String pattern;

    @Column(name = "work_type", length = 80)
    private String workType;

    @Column(length = 100)
    private String brand = "Ahaan Collection";

    @Column(name = "base_price", nullable = false)
    private BigDecimal basePrice;

    @Column(nullable = false)
    private BigDecimal mrp;

    @Column(name = "gst_rate", nullable = false)
    private BigDecimal gstRate = new BigDecimal("5.00");

    @Column(name = "hsn_code", length = 20)
    private String hsnCode = "5407";

    @Column(length = 160)
    private String dimensions;

    @Column(name = "care_instructions", length = 500)
    private String careInstructions;

    @Column(name = "saree_length_meters")
    private BigDecimal sareeLengthMeters;

    @Column(name = "blouse_piece_included")
    private Boolean blousePieceIncluded = true;

    @Column(name = "blouse_length_meters")
    private BigDecimal blouseLengthMeters;

    @Column(name = "fall_pico_available")
    private Boolean fallPicoAvailable = true;

    @Column(name = "fit_type", length = 60)
    private String fitType;

    @Column(name = "dress_length", length = 60)
    private String dressLength;

    @Column(name = "size_chart_json", columnDefinition = "TEXT")
    private String sizeChartJson;

    @Column(nullable = false)
    private boolean returnable = true;

    @Column(name = "final_sale", nullable = false)
    private boolean finalSale = false;

    @Column(name = "popularity_score", nullable = false)
    private int popularityScore = 0;

    @Column(name = "average_rating", nullable = false)
    private BigDecimal averageRating = BigDecimal.ZERO;

    @Column(name = "review_count", nullable = false)
    private int reviewCount = 0;

    @Column(nullable = false, length = 30)
    private String status = "PUBLISHED"; // DRAFT, PUBLISHED, ARCHIVED

    @Column(name = "seo_title", length = 180)
    private String seoTitle;

    @Column(name = "seo_description", length = 320)
    private String seoDescription;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Variant> variants = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<ProductMedia> media = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "product_collections",
        joinColumns = @JoinColumn(name = "product_id"),
        inverseJoinColumns = @JoinColumn(name = "collection_id")
    )
    private List<Collection> collections = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() { this.updatedAt = LocalDateTime.now(); }

    public boolean isNewlyAdded() {
        return createdAt != null && createdAt.isAfter(LocalDateTime.now().minusDays(7));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public String getProductType() { return productType; }
    public void setProductType(String productType) { this.productType = productType; }
    public String getFabric() { return fabric; }
    public void setFabric(String fabric) { this.fabric = fabric; }
    public String getOccasion() { return occasion; }
    public void setOccasion(String occasion) { this.occasion = occasion; }
    public String getPattern() { return pattern; }
    public void setPattern(String pattern) { this.pattern = pattern; }
    public String getWorkType() { return workType; }
    public void setWorkType(String workType) { this.workType = workType; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
    public BigDecimal getMrp() { return mrp; }
    public void setMrp(BigDecimal mrp) { this.mrp = mrp; }
    public BigDecimal getGstRate() { return gstRate; }
    public void setGstRate(BigDecimal gstRate) { this.gstRate = gstRate; }
    public String getHsnCode() { return hsnCode; }
    public void setHsnCode(String hsnCode) { this.hsnCode = hsnCode; }
    public String getDimensions() { return dimensions; }
    public void setDimensions(String dimensions) { this.dimensions = dimensions; }
    public String getCareInstructions() { return careInstructions; }
    public void setCareInstructions(String careInstructions) { this.careInstructions = careInstructions; }
    public BigDecimal getSareeLengthMeters() { return sareeLengthMeters; }
    public void setSareeLengthMeters(BigDecimal sareeLengthMeters) { this.sareeLengthMeters = sareeLengthMeters; }
    public Boolean getBlousePieceIncluded() { return blousePieceIncluded; }
    public void setBlousePieceIncluded(Boolean blousePieceIncluded) { this.blousePieceIncluded = blousePieceIncluded; }
    public BigDecimal getBlouseLengthMeters() { return blouseLengthMeters; }
    public void setBlouseLengthMeters(BigDecimal blouseLengthMeters) { this.blouseLengthMeters = blouseLengthMeters; }
    public Boolean getFallPicoAvailable() { return fallPicoAvailable; }
    public void setFallPicoAvailable(Boolean fallPicoAvailable) { this.fallPicoAvailable = fallPicoAvailable; }
    public String getFitType() { return fitType; }
    public void setFitType(String fitType) { this.fitType = fitType; }
    public String getDressLength() { return dressLength; }
    public void setDressLength(String dressLength) { this.dressLength = dressLength; }
    public String getSizeChartJson() { return sizeChartJson; }
    public void setSizeChartJson(String sizeChartJson) { this.sizeChartJson = sizeChartJson; }
    public boolean isReturnable() { return returnable; }
    public void setReturnable(boolean returnable) { this.returnable = returnable; }
    public boolean isFinalSale() { return finalSale; }
    public void setFinalSale(boolean finalSale) { this.finalSale = finalSale; }
    public int getPopularityScore() { return popularityScore; }
    public void setPopularityScore(int popularityScore) { this.popularityScore = popularityScore; }
    public BigDecimal getAverageRating() { return averageRating; }
    public void setAverageRating(BigDecimal averageRating) { this.averageRating = averageRating; }
    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSeoTitle() { return seoTitle; }
    public void setSeoTitle(String seoTitle) { this.seoTitle = seoTitle; }
    public String getSeoDescription() { return seoDescription; }
    public void setSeoDescription(String seoDescription) { this.seoDescription = seoDescription; }
    public List<Variant> getVariants() { return variants; }
    public void setVariants(List<Variant> variants) { this.variants = variants; }
    public List<ProductMedia> getMedia() { return media; }
    public void setMedia(List<ProductMedia> media) { this.media = media; }
    public List<Collection> getCollections() { return collections; }
    public void setCollections(List<Collection> collections) { this.collections = collections; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
