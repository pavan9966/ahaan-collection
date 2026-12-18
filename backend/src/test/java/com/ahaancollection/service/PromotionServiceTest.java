package com.ahaancollection.service;

import com.ahaancollection.entity.CartItem;
import com.ahaancollection.entity.Coupon;
import com.ahaancollection.entity.Variant;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.repository.CouponRepository;
import com.ahaancollection.repository.OrderRepository;
import com.ahaancollection.repository.SaleEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PromotionServiceTest {

    @Mock
    private CouponRepository couponRepo;
    @Mock
    private SaleEventRepository saleEventRepo;
    @Mock
    private OrderRepository orderRepo;

    private PromotionService promotionService;

    @BeforeEach
    void setUp() {
        promotionService = new PromotionService(couponRepo, saleEventRepo, orderRepo);
    }

    @Test
    void percentageCouponRespectsMaxDiscountCap() {
        Coupon c = new Coupon();
        c.setCode("WELCOME10");
        c.setDiscountType("PERCENTAGE");
        c.setDiscountValue(new BigDecimal("10"));
        c.setMaxDiscountAmount(new BigDecimal("1500"));
        c.setMinOrderValue(new BigDecimal("1000"));
        c.setValidFrom(LocalDateTime.now().minusDays(1));
        c.setValidUntil(LocalDateTime.now().plusDays(1));
        c.setActive(true);

        when(couponRepo.findByCodeIgnoreCase("WELCOME10")).thenReturn(Optional.of(c));
        when(orderRepo.countByUserIdAndStatusNot(1L, "CANCELLED")).thenReturn(0L);

        Coupon validated = promotionService.validateCoupon("WELCOME10", new BigDecimal("20000"), 1L);
        BigDecimal discount = promotionService.calculateDiscount(validated, new BigDecimal("20000"), List.of());
        assertEquals(new BigDecimal("1500"), discount);
    }

    @Test
    void welcomeCouponsRestrictedToNewUsers() {
        Coupon c = new Coupon();
        c.setCode("WELCOME5");
        c.setDiscountType("PERCENTAGE");
        c.setDiscountValue(new BigDecimal("5"));
        c.setMinOrderValue(new BigDecimal("500"));
        c.setValidFrom(LocalDateTime.now().minusDays(1));
        c.setValidUntil(LocalDateTime.now().plusDays(1));
        c.setActive(true);
        when(couponRepo.findByCodeIgnoreCase("WELCOME5")).thenReturn(Optional.of(c));

        when(orderRepo.countByUserIdAndStatusNot(1L, "CANCELLED")).thenReturn(0L);
        assertDoesNotThrow(() -> promotionService.validateCoupon("WELCOME5", new BigDecimal("1000"), 1L));

        when(orderRepo.countByUserIdAndStatusNot(2L, "CANCELLED")).thenReturn(1L);
        assertThrows(ApiException.class,
                () -> promotionService.validateCoupon("WELCOME5", new BigDecimal("1000"), 2L));
    }

    @Test
    void flatCouponNeverReducesPayableBelowZero() {
        Coupon c = new Coupon();
        c.setCode("FLAT1000");
        c.setDiscountType("FLAT");
        c.setDiscountValue(new BigDecimal("1000"));
        c.setMinOrderValue(BigDecimal.ZERO);
        c.setValidFrom(LocalDateTime.now().minusDays(1));
        c.setValidUntil(LocalDateTime.now().plusDays(1));
        c.setActive(true);

        BigDecimal discount = promotionService.calculateDiscount(c, new BigDecimal("650"), List.of());
        assertEquals(new BigDecimal("650"), discount);
    }

    @Test
    void expiredCouponThrowsBadRequest() {
        Coupon c = new Coupon();
        c.setCode("OLD50");
        c.setValidFrom(LocalDateTime.now().minusDays(10));
        c.setValidUntil(LocalDateTime.now().minusDays(1));
        c.setActive(true);

        when(couponRepo.findByCodeIgnoreCase("OLD50")).thenReturn(Optional.of(c));
        assertThrows(ApiException.class, () -> promotionService.validateCoupon("OLD50", new BigDecimal("2000")));
    }

    @Test
    void buyXGetYCalculatesFreeLowestUnit() {
        Coupon c = new Coupon();
        c.setCode("B2G1");
        c.setDiscountType("BUY_X_GET_Y");
        c.setBuyXQty(2);
        c.setGetYQty(1);

        Variant v = new Variant();
        v.setPrice(new BigDecimal("1200"));
        CartItem item = new CartItem();
        item.setVariant(v);
        item.setQuantity(3);

        BigDecimal discount = promotionService.calculateDiscount(c, new BigDecimal("3600"), List.of(item));
        assertEquals(new BigDecimal("1200"), discount);
    }
}
