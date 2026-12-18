package com.ahaancollection.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "loyalty_accounts")
public class LoyaltyAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "points_balance", nullable = false)
    private int pointsBalance = 0;

    @Column(name = "store_credit_balance", nullable = false)
    private BigDecimal storeCreditBalance = BigDecimal.ZERO;

    @Column(name = "referral_code", nullable = false, unique = true, length = 30)
    private String referralCode;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public int getPointsBalance() { return pointsBalance; }
    public void setPointsBalance(int pointsBalance) { this.pointsBalance = pointsBalance; }
    public BigDecimal getStoreCreditBalance() { return storeCreditBalance; }
    public void setStoreCreditBalance(BigDecimal storeCreditBalance) { this.storeCreditBalance = storeCreditBalance; }
    public String getReferralCode() { return referralCode; }
    public void setReferralCode(String referralCode) { this.referralCode = referralCode; }
}
