package com.ahaancollection;

import com.ahaancollection.entity.*;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.repository.*;
import com.ahaancollection.service.AdminDashboardService;
import com.ahaancollection.service.LoyaltyReleaseService;
import com.ahaancollection.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ItemLevelReturnTest {

    @Autowired private OrderService orderService;
    @Autowired private AdminDashboardService adminDashboardService;
    @Autowired private LoyaltyReleaseService loyaltyReleaseService;
    @Autowired private OrderRepository orderRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private CategoryRepository categoryRepo;
    @Autowired private ProductRepository productRepo;
    @Autowired private VariantRepository variantRepo;
    @Autowired private LoyaltyAccountRepository loyaltyRepo;
    @Autowired private ReturnRefundRepository returnRepo;
    @Autowired private CouponRepository couponRepo;

    @Test
    void partialReturnTracksOnlyReturnedItemAndPreservesUnreturnedItems() {
        User customer = userRepo.findAll().stream()
                .filter(u -> u.getRole() == Role.CUSTOMER)
                .findFirst()
                .orElseGet(() -> {
                    User u = new User();
                    u.setName("Test Return Customer");
                    u.setEmail("return-test-" + System.currentTimeMillis() + "@ahaancollection.in");
                    u.setPasswordHash("hashed");
                    u.setRole(Role.CUSTOMER);
                    u.setStatus("ACTIVE");
                    return userRepo.save(u);
                });

        List<Variant> variants = new ArrayList<>(variantRepo.findAll());
        if (variants.size() < 3) {
            Category cat = new Category();
            cat.setName("Test Sarees " + System.currentTimeMillis());
            cat.setSlug("test-sarees-" + System.currentTimeMillis());
            cat = categoryRepo.save(cat);

            for (int i = variants.size(); i < 3; i++) {
                Product p = new Product();
                p.setName("Test Silk Saree " + i);
                p.setSlug("test-silk-saree-" + i + "-" + System.currentTimeMillis());
                p.setCategory(cat);
                p.setBasePrice(new BigDecimal("1000.00"));
                p.setMrp(new BigDecimal("1200.00"));
                p.setFabric("Silk");
                p.setStatus("ACTIVE");
                p.setReturnable(true);
                p = productRepo.save(p);

                Variant v = new Variant();
                v.setProduct(p);
                v.setSku("TEST-SKU-" + i + "-" + System.currentTimeMillis());
                v.setSize("FREE_SIZE");
                v.setColour("Crimson");
                v.setPrice(new BigDecimal("1000.00"));
                v.setStock(10);
                v.setReservedStock(0);
                v.setActive(true);
                variants.add(variantRepo.save(v));
            }
        }

        LoyaltyAccount la = loyaltyRepo.findByUserId(customer.getId()).orElseGet(() -> {
            LoyaltyAccount created = new LoyaltyAccount();
            created.setUserId(customer.getId());
            created.setReferralCode("REF-" + customer.getId() + "-" + (System.currentTimeMillis() % 10000));
            return loyaltyRepo.save(created);
        });
        la.setPointsBalance(100);
        loyaltyRepo.save(la);

        Order order = new Order();
        order.setOrderNumber("AHAAN-TEST-3ITEM-" + System.currentTimeMillis());
        order.setUserId(customer.getId());
        order.setShippingAddressJson("{\"name\":\"Test\",\"line1\":\"123 Silk St\"}");
        order.setBillingAddressJson("{\"name\":\"Test\",\"line1\":\"123 Silk St\"}");
        order.setStatus("DELIVERED");
        order.setPaymentStatus("PAID");
        order.setPaymentMethod("RAZORPAY");
        order.setDeliveredAt(LocalDateTime.now().minusDays(1));

        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < 3; i++) {
            Variant v = variants.get(i);
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setVariant(v);
            oi.setProductName(v.getProduct().getName());
            oi.setSku(v.getSku());
            oi.setSize(v.getSize());
            oi.setColour(v.getColour());
            oi.setQuantity(1);
            oi.setUnitPrice(new BigDecimal("1000.00"));
            oi.setTaxAmount(new BigDecimal("47.62"));
            oi.setReturnable(true);
            order.getItems().add(oi);
            total = total.add(new BigDecimal("1000.00"));
        }
        order.setSubtotal(total);
        order.setTotalAmount(total);
        order.setLoyaltyPointsEarned(30);
        order.setLoyaltyPointsCredited(false);
        order = orderRepo.save(order);

        OrderItem returnedItem = order.getItems().get(0);
        OrderItem unreturnedItem1 = order.getItems().get(1);
        OrderItem unreturnedItem2 = order.getItems().get(2);

        // 1. Request return for ONLY item 0
        ReturnRefund rr = orderService.requestReturn(
                customer.getId(), returnedItem.getId(), "RETURN", "Size / Fit issue", null, "ORIGINAL_SOURCE");
        assertEquals("PENDING", rr.getStatus());
        assertEquals(new BigDecimal("1000.00"), rr.getRefundAmount());

        Order reloaded = orderRepo.findById(order.getId()).orElseThrow();
        assertEquals("PARTIALLY_RETURNED", reloaded.getStatus());
        assertEquals("Return request raised", reloaded.getInternalNotes());
        orderService.populateItemReturnMetadata(reloaded);
        assertEquals("RETURN_REQUESTED", reloaded.getItems().get(0).getItemStatus());
        assertEquals("DELIVERED", reloaded.getItems().get(1).getItemStatus());
        assertEquals("DELIVERED", reloaded.getItems().get(2).getItemStatus());
        assertNull(reloaded.getItems().get(1).getReturnStatus());
        assertNull(reloaded.getItems().get(2).getReturnStatus());

        // 2. Approve & refund ONLY item 0
        orderService.processReturnByAdmin(rr.getId(), "APPROVED", "ORIGINAL_SOURCE", null, "Approved");
        assertEquals("Return approved", orderRepo.findById(order.getId()).orElseThrow().getInternalNotes());
        orderService.processReturnByAdmin(rr.getId(), "APPROVED_REFUNDED_TO_SOURCE", "ORIGINAL_SOURCE", null, "Refunded");

        Order afterRefund = orderRepo.findById(order.getId()).orElseThrow();
        assertEquals("Return approved & refunded", afterRefund.getInternalNotes());
        assertEquals("PARTIALLY_RETURNED", afterRefund.getStatus());
        assertEquals("PARTIALLY_REFUNDED", afterRefund.getPaymentStatus());
        orderService.populateItemReturnMetadata(afterRefund);
        assertEquals(0, new BigDecimal("3000.00").compareTo(afterRefund.getOrderTotal()));
        assertEquals(0, new BigDecimal("1000.00").compareTo(afterRefund.getTotalRefundedAmount()));
        assertEquals("REFUNDED", afterRefund.getItems().get(0).getItemStatus());
        assertEquals("DELIVERED", afterRefund.getItems().get(1).getItemStatus());
        assertEquals("DELIVERED", afterRefund.getItems().get(2).getItemStatus());

        // Loyalty points were still pending (within 7-day window): available balance remains 100, pending reduced from 30 to 20
        LoyaltyAccount afterLoyalty = loyaltyRepo.findByUserId(customer.getId()).orElseThrow();
        assertEquals(100, afterLoyalty.getPointsBalance());
        assertFalse(afterRefund.isLoyaltyPointsCredited());
        assertEquals(20, afterRefund.getLoyaltyPointsEarned());
        assertEquals(1, returnRepo.findByOrderItemId(returnedItem.getId()).size());
        assertTrue(returnRepo.findByOrderItemId(unreturnedItem1.getId()).isEmpty());
        assertTrue(returnRepo.findByOrderItemId(unreturnedItem2.getId()).isEmpty());
    }

    @Test
    void percentageCouponDeductsPercentageShareFromPartialReturn() {
        User customer = ensureTestCustomer();
        List<Variant> variants = ensureTestVariants(2);

        String code = "PCT10TEST" + (System.currentTimeMillis() % 10000);
        Coupon coupon = new Coupon();
        coupon.setCode(code);
        coupon.setDiscountType("PERCENTAGE");
        coupon.setDiscountValue(new BigDecimal("10.00"));
        coupon.setValidFrom(LocalDateTime.now().minusDays(1));
        coupon.setValidUntil(LocalDateTime.now().plusDays(30));
        coupon.setActive(true);
        couponRepo.save(coupon);

        Order order = createDeliveredOrder(customer, variants, List.of(new BigDecimal("1000.00"), new BigDecimal("2000.00")),
                new BigDecimal("3000.00"), new BigDecimal("300.00"), new BigDecimal("2700.00"), code);

        OrderItem item0 = order.getItems().get(0); // Rs. 1000
        ReturnRefund rr = orderService.requestReturn(
                customer.getId(), item0.getId(), "RETURN", "Size / Fit issue", null, "ORIGINAL_SOURCE");

        assertEquals(0, new BigDecimal("1000.00").compareTo(rr.getGrossAmount()));
        assertEquals(0, new BigDecimal("100.00").compareTo(rr.getCouponDeduction()));
        assertEquals(0, new BigDecimal("900.00").compareTo(rr.getRefundAmount()));
    }

    @Test
    void flatCouponProRatesDiscountShareAcrossOrderSubtotal() {
        User customer = ensureTestCustomer();
        List<Variant> variants = ensureTestVariants(2);

        String code = "FLAT500TEST" + (System.currentTimeMillis() % 10000);
        Coupon coupon = new Coupon();
        coupon.setCode(code);
        coupon.setDiscountType("FLAT");
        coupon.setDiscountValue(new BigDecimal("500.00"));
        coupon.setValidFrom(LocalDateTime.now().minusDays(1));
        coupon.setValidUntil(LocalDateTime.now().plusDays(30));
        coupon.setActive(true);
        couponRepo.save(coupon);

        // Subtotal 2500, flat discount 500 -> paid 2000. Returning 1000 item: 500 * (1000/2500) = 200 deduction -> 800 refund.
        Order order = createDeliveredOrder(customer, variants, List.of(new BigDecimal("1000.00"), new BigDecimal("1500.00")),
                new BigDecimal("2500.00"), new BigDecimal("500.00"), new BigDecimal("2000.00"), code);

        OrderItem item0 = order.getItems().get(0);
        ReturnRefund rr = orderService.requestReturn(
                customer.getId(), item0.getId(), "RETURN", "Size / Fit issue", null, "ORIGINAL_SOURCE");

        assertEquals(0, new BigDecimal("1000.00").compareTo(rr.getGrossAmount()));
        assertEquals(0, new BigDecimal("200.00").compareTo(rr.getCouponDeduction()));
        assertEquals(0, new BigDecimal("800.00").compareTo(rr.getRefundAmount()));
    }

    @Test
    void delayedLoyaltyPointsCreditOnlyAfterReturnWindowClosesAndIdempotently() {
        User customer = ensureTestCustomer();
        List<Variant> variants = ensureTestVariants(1);

        LoyaltyAccount la = loyaltyRepo.findByUserId(customer.getId()).orElseGet(() -> {
            LoyaltyAccount created = new LoyaltyAccount();
            created.setUserId(customer.getId());
            created.setReferralCode("REF-DELAY-" + (System.currentTimeMillis() % 10000));
            return loyaltyRepo.save(created);
        });
        la.setPointsBalance(50);
        loyaltyRepo.save(la);

        Order order = createDeliveredOrder(customer, variants, List.of(new BigDecimal("2500.00")),
                new BigDecimal("2500.00"), BigDecimal.ZERO, new BigDecimal("2500.00"), null);
        order.setDeliveredAt(LocalDateTime.now().minusDays(2));
        order.setLoyaltyPointsEarned(25);
        order.setLoyaltyPointsCredited(false);
        orderRepo.save(order);

        // Within 7-day return window: must NOT credit
        int releasedEarly = loyaltyReleaseService.releaseEligibleLoyaltyPointsForUser(customer.getId());
        assertEquals(0, releasedEarly);
        assertEquals(50, loyaltyRepo.findByUserId(customer.getId()).orElseThrow().getPointsBalance());

        // Advance past 7-day return window with no returns: must credit 25 pts once
        order.setDeliveredAt(LocalDateTime.now().minusDays(8));
        orderRepo.save(order);

        int releasedAfter = loyaltyReleaseService.releaseEligibleLoyaltyPointsForUser(customer.getId());
        assertEquals(1, releasedAfter);
        assertEquals(75, loyaltyRepo.findByUserId(customer.getId()).orElseThrow().getPointsBalance());
        assertTrue(orderRepo.findById(order.getId()).orElseThrow().isLoyaltyPointsCredited());

        // Second run must be idempotent (no duplicate credit)
        int releasedAgain = loyaltyReleaseService.releaseEligibleLoyaltyPointsForUser(customer.getId());
        assertEquals(0, releasedAgain);
        assertEquals(75, loyaltyRepo.findByUserId(customer.getId()).orElseThrow().getPointsBalance());
    }

    @Test
    void customerLifetimeValueExcludesCancelledPendingAndReturnedItems() {
        User customer = new User();
        customer.setName("LTV Test Customer");
        customer.setEmail("ltv-test-" + System.currentTimeMillis() + "@ahaancollection.in");
        customer.setPasswordHash("hashed");
        customer.setRole(Role.CUSTOMER);
        customer.setStatus("ACTIVE");
        customer = userRepo.save(customer);

        List<Variant> variants = ensureTestVariants(3);

        // 1. Cancelled order (Rs. 2000) -> 0 LTV
        Order cancelled = createDeliveredOrder(customer, variants, List.of(new BigDecimal("2000.00")),
                new BigDecimal("2000.00"), BigDecimal.ZERO, new BigDecimal("2000.00"), null);
        cancelled.setStatus("CANCELLED");
        orderRepo.save(cancelled);

        // 2. Pending / Confirmed order (Rs. 1500) -> 0 LTV
        Order confirmed = createDeliveredOrder(customer, variants, List.of(new BigDecimal("1500.00")),
                new BigDecimal("1500.00"), BigDecimal.ZERO, new BigDecimal("1500.00"), null);
        confirmed.setStatus("CONFIRMED");
        orderRepo.save(confirmed);

        // 3. Fully delivered & refunded order (Rs. 1200) -> 0 LTV
        Order fullRefunded = createDeliveredOrder(customer, variants, List.of(new BigDecimal("1200.00")),
                new BigDecimal("1200.00"), BigDecimal.ZERO, new BigDecimal("1200.00"), null);
        ReturnRefund fullRr = orderService.requestReturn(
                customer.getId(), fullRefunded.getItems().get(0).getId(), "RETURN", "Size / Fit issue", null, "ORIGINAL_SOURCE");
        orderService.processReturnByAdmin(fullRr.getId(), "APPROVED", "ORIGINAL_SOURCE", null, "Approved");
        orderService.processReturnByAdmin(fullRr.getId(), "APPROVED_REFUNDED_TO_SOURCE", "ORIGINAL_SOURCE", null, "Refunded");

        // 4. Partially returned delivered order (Rs. 3000 total, Rs. 1000 item returned) -> Rs. 2000 LTV
        Order partialOrder = createDeliveredOrder(customer, variants,
                List.of(new BigDecimal("1000.00"), new BigDecimal("2000.00")),
                new BigDecimal("3000.00"), BigDecimal.ZERO, new BigDecimal("3000.00"), null);
        ReturnRefund partialRr = orderService.requestReturn(
                customer.getId(), partialOrder.getItems().get(0).getId(), "RETURN", "Size / Fit issue", null, "ORIGINAL_SOURCE");
        orderService.processReturnByAdmin(partialRr.getId(), "APPROVED", "ORIGINAL_SOURCE", null, "Approved");
        orderService.processReturnByAdmin(partialRr.getId(), "APPROVED_REFUNDED_TO_SOURCE", "ORIGINAL_SOURCE", null, "Refunded");

        BigDecimal ltv = orderService.calculateCustomerLifetimeValue(customer.getId());
        assertEquals(0, new BigDecimal("2000.00").compareTo(ltv));

        // Verify todayReturnAmount in dashboard metrics reflects net item returns (1200 + 1000 = 2200), not full order total (1200 + 3000)
        BigDecimal todayReturnAmt = (BigDecimal) adminDashboardService.getDashboardMetrics().get("todayReturnAmount");
        assertTrue(todayReturnAmt.compareTo(new BigDecimal("2200.00")) >= 0);
    }

    @Test
    void couponDeductedWhenRetainedCartDropsBelowMinOrderValue() {
        User customer = ensureTestCustomer();
        List<Variant> variants = ensureTestVariants(2);

        String code = "FESTIVE500T" + (System.currentTimeMillis() % 10000);
        Coupon coupon = new Coupon();
        coupon.setCode(code);
        coupon.setDiscountType("FLAT");
        coupon.setDiscountValue(new BigDecimal("500.00"));
        coupon.setMinOrderValue(new BigDecimal("4999.00"));
        coupon.setValidFrom(LocalDateTime.now().minusDays(1));
        coupon.setValidUntil(LocalDateTime.now().plusDays(30));
        coupon.setActive(true);
        couponRepo.save(coupon);

        // Subtotal 6396 (1899 + 4497), discount 500 -> paid 5896.
        // Returning 1899 drops retainedSubtotal to 4497 < 4999 minOrderValue -> full Rs. 500 coupon deducted -> refund 1399.
        Order order = createDeliveredOrder(customer, variants, List.of(new BigDecimal("1899.00"), new BigDecimal("4497.00")),
                new BigDecimal("6396.00"), new BigDecimal("500.00"), new BigDecimal("5896.00"), code);

        ReturnRefund rr = orderService.requestReturn(
                customer.getId(), order.getItems().get(0).getId(), "RETURN", "Size / Fit issue", null, "ORIGINAL_SOURCE");

        assertEquals(0, new BigDecimal("1899.00").compareTo(rr.getGrossAmount()));
        assertEquals(0, new BigDecimal("500.00").compareTo(rr.getCouponDeduction()));
        assertEquals(0, new BigDecimal("1399.00").compareTo(rr.getRefundAmount()));
    }

    @Test
    void percentageCouponFullOrderDiscountClawedBackWhenRetainedCartBelowMinOrderValue() {
        User customer = ensureTestCustomer();
        List<Variant> variants = ensureTestVariants(2);

        String code = "WELCOME10T" + (System.currentTimeMillis() % 10000);
        Coupon coupon = new Coupon();
        coupon.setCode(code);
        coupon.setDiscountType("PERCENTAGE");
        coupon.setDiscountValue(new BigDecimal("10.00"));
        coupon.setMinOrderValue(new BigDecimal("1999.00"));
        coupon.setValidFrom(LocalDateTime.now().minusDays(1));
        coupon.setValidUntil(LocalDateTime.now().plusDays(30));
        coupon.setActive(true);
        couponRepo.save(coupon);

        // Subtotal 2897 (1399 + 1498), 10% off = 289.70 -> paid 2607.30.
        // Returning 1399 drops retainedSubtotal to 1498 < 1999 minOrderValue -> full 289.70 coupon clawed back -> refund 1109.30.
        Order order = createDeliveredOrder(customer, variants, List.of(new BigDecimal("1399.00"), new BigDecimal("1498.00")),
                new BigDecimal("2897.00"), new BigDecimal("289.70"), new BigDecimal("2607.30"), code);

        ReturnRefund rr = orderService.requestReturn(
                customer.getId(), order.getItems().get(0).getId(), "RETURN", "Size / Fit issue", null, "ORIGINAL_SOURCE");

        assertEquals(0, new BigDecimal("1399.00").compareTo(rr.getGrossAmount()));
        assertEquals(0, new BigDecimal("289.70").compareTo(rr.getCouponDeduction()));
        assertEquals(0, new BigDecimal("1109.30").compareTo(rr.getRefundAmount()));
    }

    @Test
    void bogoOrderMarksSecondItemFreeAndVoidsReturnRequests() {
        User customer = ensureTestCustomer();
        List<Variant> variants = ensureTestVariants(2);

        String code = "BOGOTEST" + (System.currentTimeMillis() % 10000);
        Coupon coupon = new Coupon();
        coupon.setCode(code);
        coupon.setDiscountType("BUY_X_GET_Y");
        coupon.setBuyXQty(1);
        coupon.setGetYQty(1);
        coupon.setDiscountValue(BigDecimal.ZERO);
        coupon.setValidFrom(LocalDateTime.now().minusDays(1));
        coupon.setValidUntil(LocalDateTime.now().plusDays(30));
        coupon.setActive(true);
        couponRepo.save(coupon);

        Order order = createDeliveredOrder(customer, variants, List.of(new BigDecimal("1500.00"), new BigDecimal("1000.00")),
                new BigDecimal("2500.00"), new BigDecimal("1000.00"), new BigDecimal("1500.00"), code);
        order.getItems().forEach(oi -> oi.setReturnable(false));
        order.getItems().get(1).setBogoFree(true);
        order = orderRepo.save(order);

        orderService.populateItemReturnMetadata(order);
        assertTrue(order.isBogoOrder());
        assertTrue(order.getItems().get(1).isBogoFree());

        Long itemId = order.getItems().get(0).getId();
        ApiException ex = assertThrows(ApiException.class, () ->
                orderService.requestReturn(customer.getId(), itemId, "RETURN", "Size / Fit issue", null, "ORIGINAL_SOURCE"));
        assertTrue(ex.getMessage().contains("void by default"));
    }

    private User ensureTestCustomer() {
        return userRepo.findAll().stream()
                .filter(u -> u.getRole() == Role.CUSTOMER)
                .findFirst()
                .orElseGet(() -> {
                    User u = new User();
                    u.setName("Test Return Customer");
                    u.setEmail("return-test-" + System.currentTimeMillis() + "@ahaancollection.in");
                    u.setPasswordHash("hashed");
                    u.setRole(Role.CUSTOMER);
                    u.setStatus("ACTIVE");
                    return userRepo.save(u);
                });
    }

    private List<Variant> ensureTestVariants(int count) {
        List<Variant> variants = new ArrayList<>(variantRepo.findAll());
        if (variants.size() < count) {
            Category cat = new Category();
            cat.setName("Test Sarees " + System.currentTimeMillis());
            cat.setSlug("test-sarees-" + System.currentTimeMillis());
            cat = categoryRepo.save(cat);

            for (int i = variants.size(); i < count; i++) {
                Product p = new Product();
                p.setName("Test Silk Saree " + i);
                p.setSlug("test-silk-saree-" + i + "-" + System.currentTimeMillis());
                p.setCategory(cat);
                p.setBasePrice(new BigDecimal("1000.00"));
                p.setMrp(new BigDecimal("1200.00"));
                p.setFabric("Silk");
                p.setStatus("ACTIVE");
                p.setReturnable(true);
                p = productRepo.save(p);

                Variant v = new Variant();
                v.setProduct(p);
                v.setSku("TEST-SKU-" + i + "-" + System.currentTimeMillis());
                v.setSize("FREE_SIZE");
                v.setColour("Crimson");
                v.setPrice(new BigDecimal("1000.00"));
                v.setStock(10);
                v.setReservedStock(0);
                v.setActive(true);
                variants.add(variantRepo.save(v));
            }
        }
        return variants;
    }

    private Order createDeliveredOrder(User customer, List<Variant> variants, List<BigDecimal> prices,
                                       BigDecimal subtotal, BigDecimal discount, BigDecimal total, String couponCode) {
        Order order = new Order();
        order.setOrderNumber("AHAAN-CPN-" + System.currentTimeMillis() + "-" + (int) (Math.random() * 1000));
        order.setUserId(customer.getId());
        order.setShippingAddressJson("{\"name\":\"Test\",\"line1\":\"123 Silk St\"}");
        order.setBillingAddressJson("{\"name\":\"Test\",\"line1\":\"123 Silk St\"}");
        order.setStatus("DELIVERED");
        order.setPaymentStatus("PAID");
        order.setPaymentMethod("RAZORPAY");
        order.setDeliveredAt(LocalDateTime.now().minusDays(1));
        order.setSubtotal(subtotal);
        order.setDiscountAmount(discount);
        order.setTotalAmount(total);
        order.setCouponCode(couponCode);

        for (int i = 0; i < prices.size(); i++) {
            Variant v = variants.get(i);
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setVariant(v);
            oi.setProductName(v.getProduct().getName());
            oi.setSku(v.getSku());
            oi.setSize(v.getSize());
            oi.setColour(v.getColour());
            oi.setQuantity(1);
            oi.setUnitPrice(prices.get(i));
            oi.setTaxAmount(BigDecimal.ZERO);
            oi.setReturnable(true);
            order.getItems().add(oi);
        }
        return orderRepo.save(order);
    }
}
