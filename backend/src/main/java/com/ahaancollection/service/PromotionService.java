package com.ahaancollection.service;

import com.ahaancollection.entity.CartItem;
import com.ahaancollection.entity.Coupon;
import com.ahaancollection.entity.SaleEvent;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.repository.CouponRepository;
import com.ahaancollection.repository.OrderRepository;
import com.ahaancollection.repository.SaleEventRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PromotionService {

    private final CouponRepository couponRepo;
    private final SaleEventRepository saleEventRepo;
    private final OrderRepository orderRepo;

    public PromotionService(CouponRepository couponRepo, SaleEventRepository saleEventRepo, OrderRepository orderRepo) {
        this.couponRepo = couponRepo;
        this.saleEventRepo = saleEventRepo;
        this.orderRepo = orderRepo;
    }

    public Coupon validateCoupon(String code, BigDecimal subtotal) {
        return validateCoupon(code, subtotal, null);
    }

    public Coupon validateCoupon(String code, BigDecimal subtotal, Long userId) {
        Coupon coupon = couponRepo.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid coupon code: " + code));

        if ("WELCOME10".equalsIgnoreCase(coupon.getCode()) || "WELCOME5".equalsIgnoreCase(coupon.getCode())) {
            if (userId == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "WELCOME10 and WELCOME5 are valid for new users only. Please sign in with a new account.");
            }
            if (orderRepo.countByUserIdAndStatusNot(userId, "CANCELLED") > 0) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "WELCOME10 and WELCOME5 are valid for new users only (first order).");
            }
        }

        LocalDateTime now = LocalDateTime.now();
        if (!coupon.isActive() || now.isBefore(coupon.getValidFrom()) || now.isAfter(coupon.getValidUntil())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This coupon has expired or is inactive.");
        }
        if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This coupon has reached its usage limit.");
        }
        if (subtotal.compareTo(coupon.getMinOrderValue()) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Minimum order value of Rs. " + coupon.getMinOrderValue() + " is required for this coupon.");
        }
        return coupon;
    }

    /**
     * BR-4: Payable amount can never be reduced below zero.
     */
    public BigDecimal calculateDiscount(Coupon coupon, BigDecimal subtotal, List<CartItem> items) {
        if (coupon == null) return BigDecimal.ZERO;

        BigDecimal discount = switch (coupon.getDiscountType()) {
            case "PERCENTAGE" -> {
                BigDecimal raw = subtotal.multiply(coupon.getDiscountValue())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                yield coupon.getMaxDiscountAmount() != null ? raw.min(coupon.getMaxDiscountAmount()) : raw;
            }
            case "FLAT" -> coupon.getDiscountValue();
            case "BUY_X_GET_Y" -> calculateBuyXGetYDiscount(coupon, items);
            case "FREE_SHIPPING" -> BigDecimal.ZERO;
            default -> BigDecimal.ZERO;
        };

        // Never exceed subtotal
        return discount.min(subtotal).max(BigDecimal.ZERO);
    }

    private BigDecimal calculateBuyXGetYDiscount(Coupon coupon, List<CartItem> items) {
        if (coupon.getBuyXQty() == null || coupon.getGetYQty() == null || items == null) return BigDecimal.ZERO;
        int totalQty = items.stream().mapToInt(CartItem::getQuantity).sum();
        int bundleSize = coupon.getBuyXQty() + coupon.getGetYQty();
        if (totalQty < bundleSize) return BigDecimal.ZERO;

        int freeItems = (totalQty / bundleSize) * coupon.getGetYQty();
        BigDecimal minUnitPrice = items.stream()
                .map(i -> i.getVariant().getPrice())
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        return minUnitPrice.multiply(BigDecimal.valueOf(freeItems));
    }

    public List<SaleEvent> getActiveSaleEvents() {
        LocalDateTime now = LocalDateTime.now();
        return saleEventRepo.findByActiveTrueAndStartsAtBeforeAndEndsAtAfter(now, now);
    }
}
