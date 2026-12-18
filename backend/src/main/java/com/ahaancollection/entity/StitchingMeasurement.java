package com.ahaancollection.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stitching_measurements")
public class StitchingMeasurement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "profile_name", nullable = false, length = 80)
    private String profileName;

    @Column(name = "preferred_dress_size", length = 20)
    private String preferredDressSize;

    @Column(name = "bust_inches")
    private BigDecimal bustInches;

    @Column(name = "waist_inches")
    private BigDecimal waistInches;

    @Column(name = "hip_inches")
    private BigDecimal hipInches;

    @Column(name = "shoulder_inches")
    private BigDecimal shoulderInches;

    @Column(name = "sleeve_length_inches")
    private BigDecimal sleeveLengthInches;

    @Column(name = "blouse_length_inches")
    private BigDecimal blouseLengthInches;

    @Column(name = "dress_length_inches")
    private BigDecimal dressLengthInches;

    @Column(length = 500)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getProfileName() { return profileName; }
    public void setProfileName(String profileName) { this.profileName = profileName; }
    public String getPreferredDressSize() { return preferredDressSize; }
    public void setPreferredDressSize(String preferredDressSize) { this.preferredDressSize = preferredDressSize; }
    public BigDecimal getBustInches() { return bustInches; }
    public void setBustInches(BigDecimal bustInches) { this.bustInches = bustInches; }
    public BigDecimal getWaistInches() { return waistInches; }
    public void setWaistInches(BigDecimal waistInches) { this.waistInches = waistInches; }
    public BigDecimal getHipInches() { return hipInches; }
    public void setHipInches(BigDecimal hipInches) { this.hipInches = hipInches; }
    public BigDecimal getShoulderInches() { return shoulderInches; }
    public void setShoulderInches(BigDecimal shoulderInches) { this.shoulderInches = shoulderInches; }
    public BigDecimal getSleeveLengthInches() { return sleeveLengthInches; }
    public void setSleeveLengthInches(BigDecimal sleeveLengthInches) { this.sleeveLengthInches = sleeveLengthInches; }
    public BigDecimal getBlouseLengthInches() { return blouseLengthInches; }
    public void setBlouseLengthInches(BigDecimal blouseLengthInches) { this.blouseLengthInches = blouseLengthInches; }
    public BigDecimal getDressLengthInches() { return dressLengthInches; }
    public void setDressLengthInches(BigDecimal dressLengthInches) { this.dressLengthInches = dressLengthInches; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
