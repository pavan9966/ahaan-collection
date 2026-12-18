package com.ahaancollection;

import com.ahaancollection.entity.*;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.repository.*;
import com.ahaancollection.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AhaanCollectionE2EIntegrationTest {

    @Autowired private AuthService authService;
    @Autowired private CartService cartService;
    @Autowired private OrderService orderService;
    @Autowired private RazorpayService razorpayService;
    @Autowired private InvoiceService invoiceService;
    @Autowired private CategoryRepository categoryRepo;
    @Autowired private ProductRepository productRepo;
    @Autowired private VariantRepository variantRepo;
    @Autowired private OrderRepository orderRepo;
    @Autowired private CouponRepository couponRepo;
    @Autowired private ServiceablePincodeRepository pincodeRepo;

    private Variant lastUnitVariant;

    @BeforeEach
    void setupCatalog() {
        Category cat = new Category();
        cat.setName("Silk Sarees");
        cat.setSlug("silk-sarees-test");
        cat.setReturnWindowDays(7);
        cat = categoryRepo.save(cat);

        Product p = new Product();
        p.setName("Red Silk Saree");
        p.setSlug("red-silk-saree-test");
        p.setCategory(cat);
        p.setProductType("SAREE");
        p.setFabric("Silk");
        p.setBasePrice(new BigDecimal("5000.00"));
        p.setMrp(new BigDecimal("6000.00"));
        p.setGstRate(new BigDecimal("5.00"));
        p.setStatus("PUBLISHED");

        Variant v = new Variant();
        v.setProduct(p);
        v.setSku("TEST-RED-SILK-1");
        v.setColour("Red");
        v.setSize("FREE_SIZE");
        v.setPrice(new BigDecimal("5000.00"));
        v.setStock(1); // Exactly 1 unit to test oversell protection
        p.getVariants().add(v);
        p = productRepo.save(p);
        lastUnitVariant = p.getVariants().get(0);

        Coupon c = new Coupon();
        c.setCode("TEST10");
        c.setDiscountType("PERCENTAGE");
        c.setDiscountValue(new BigDecimal("10"));
        c.setMinOrderValue(new BigDecimal("1000"));
        c.setValidFrom(LocalDateTime.now().minusDays(1));
        c.setValidUntil(LocalDateTime.now().plusDays(1));
        c.setActive(true);
        couponRepo.save(c);

        ServiceablePincode sp = new ServiceablePincode();
        sp.setPincode("560001");
        sp.setCity("Bengaluru");
        sp.setState("Karnataka");
        sp.setZone("SOUTH");
        sp.setCodAvailable(true);
        sp.setEstimatedDays(2);
        sp.setServiceable(true);
        pincodeRepo.save(sp);
    }

    @Test
    void fullCustomerJourneyAndLastUnitOversellProtection() {
        // 1. Register & verify
        Map<String, Object> reg = authService.registerWithEmail(
                "Asha", "asha@test.com", "9999988888", "Pass@123", null, null);
        String otp = (String) reg.get("sandboxOtp");
        Map<String, Object> verified = authService.verifyAccount("asha@test.com", otp);
        @SuppressWarnings("unchecked")
        Long userId = ((Number) ((Map<String, Object>) verified.get("user")).get("id")).longValue();

        // 2. Add to cart & apply coupon
        cartService.addItem(userId, null, lastUnitVariant.getId(), 1, false, false, false, null);
        Map<String, Object> cart = cartService.applyCoupon(userId, null, "TEST10");
        assertEquals(new BigDecimal("500.00"), cart.get("discount"));
        assertEquals(new BigDecimal("4500.00"), cart.get("total"));

        // 3. Place order via UPI
        Map<String, Object> checkout = orderService.placeOrder(
                userId, null, "asha@test.com", "9999988888",
                "Bengaluru 560001", "Bengaluru 560001", "560001",
                "STANDARD", false, null, "UPI", "idem-123", null);
        Order order = (Order) checkout.get("order");
        assertNotNull(order.getOrderNumber());

        // 4. Second user cannot buy the last reserved/sold unit
        assertThrows(ApiException.class, () ->
                cartService.addItem(null, "guest-2", lastUnitVariant.getId(), 1, false, false, false, null));

        // 5. Confirm payment & generate GST invoice PDF
        Order confirmed = orderService.confirmPayment(order.getOrderNumber(), "PAY-REF-1", true, null);
        assertEquals("CONFIRMED", confirmed.getStatus());
        assertEquals("PAID", confirmed.getPaymentStatus());

        byte[] pdf = invoiceService.generateGstInvoicePdf(confirmed);
        assertTrue(pdf.length > 500);

        // 6. Shipped order cannot be cancelled; pre-shipment cancel restores stock
        confirmed.setStatus("SHIPPED");
        assertThrows(ApiException.class, () -> orderService.cancelOrder(confirmed.getOrderNumber(), userId, false));
        confirmed.setStatus("CONFIRMED");

        Order cancelled = orderService.cancelOrder(confirmed.getOrderNumber(), userId, false);
        assertEquals("CANCELLED", cancelled.getStatus());
        assertEquals("REFUNDED", cancelled.getPaymentStatus());
        Variant reloaded = variantRepo.findById(lastUnitVariant.getId()).orElseThrow();
        assertEquals(1, reloaded.getAvailableStock());

        // 7. Cancelled order is locked against admin updates
        assertThrows(ApiException.class, () ->
                orderService.updateOrderStatusByAdmin(cancelled.getOrderNumber(), "SHIPPED", "Should fail"));
    }

    @Test
    void returnRequestEnforcesStrict7DayDeliveryWindow() {
        Map<String, Object> reg = authService.registerWithEmail(
                "Meera", "meera@test.com", "9999977777", "Pass@123", null, null);
        String otp = (String) reg.get("sandboxOtp");
        Map<String, Object> verified = authService.verifyAccount("meera@test.com", otp);
        @SuppressWarnings("unchecked")
        Long userId = ((Number) ((Map<String, Object>) verified.get("user")).get("id")).longValue();

        cartService.addItem(userId, null, lastUnitVariant.getId(), 1, false, false, false, null);
        Map<String, Object> checkout = orderService.placeOrder(
                userId, null, "meera@test.com", "9999977777",
                "Bengaluru 560001", "Bengaluru 560001", "560001",
                "STANDARD", false, null, "COD", "idem-ret-1", null);
        Order order = (Order) checkout.get("order");
        Long itemId = order.getItems().get(0).getId();

        // Mark delivered 8 days ago -> return must be rejected
        order.setStatus("DELIVERED");
        order.setDeliveredAt(java.time.LocalDateTime.now().minusDays(8));
        assertThrows(ApiException.class, () ->
                orderService.requestReturn(userId, itemId, "RETURN", "Size issue", null));

        // Mark delivered 2 days ago -> non-size/fit without photo must be rejected
        order.setDeliveredAt(java.time.LocalDateTime.now().minusDays(2));
        assertThrows(ApiException.class, () ->
                orderService.requestReturn(userId, itemId, "RETURN", "Damaged or defective item", null));

        // COD order cannot request refund to ORIGINAL_SOURCE
        assertThrows(ApiException.class, () ->
                orderService.requestReturn(userId, itemId, "RETURN", "Damaged or defective item",
                        "[\"/uploads/returns/photo1.jpg\"]", "ORIGINAL_SOURCE"));

        // Non-size/fit with uploaded photo succeeds with initial status PENDING and STORE_CREDIT for COD
        ReturnRefund rr = orderService.requestReturn(
                userId, itemId, "RETURN", "Damaged or defective item",
                "[\"/uploads/returns/photo1.jpg\"]", "STORE_CREDIT");
        assertEquals("PENDING", rr.getStatus());
        assertEquals("STORE_CREDIT", rr.getRefundMethod());
        assertEquals("RETURN_REQUESTED", order.getStatus());

        // Return-requested orders reject normal fulfillment status changes
        assertThrows(ApiException.class, () ->
                orderService.updateOrderStatusByAdmin(order.getOrderNumber(), "SHIPPED", "Should fail"));

        // Cannot initiate refund before APPROVED
        assertThrows(ApiException.class, () ->
                orderService.processReturnByAdmin(rr.getId(), "APPROVED_REFUNDED_TO_STORE_CREDIT", "STORE_CREDIT", null, null));

        // Approve then refund to Store Credit
        ReturnRefund approved = orderService.processReturnByAdmin(rr.getId(), "APPROVED", null, null, "Verified");
        assertEquals("APPROVED", approved.getStatus());
        assertEquals("RETURNED", orderRepo.findById(order.getId()).orElseThrow().getStatus());
        ReturnRefund refunded = orderService.processReturnByAdmin(rr.getId(), "APPROVED_REFUNDED_TO_STORE_CREDIT", "STORE_CREDIT", null, "Credited");
        assertEquals("APPROVED_REFUNDED_TO_STORE_CREDIT", refunded.getStatus());
    }

    @Test
    void socialLoginCreatesNewCustomerAndSignsInExistingCustomer() {
        Map<String, Object> first = authService.socialLogin("GOOGLE", "google-sub-101", "divya@gmail.com", "Divya Patel");
        assertNotNull(first.get("accessToken"));
        @SuppressWarnings("unchecked")
        Map<String, Object> firstUser = (Map<String, Object>) first.get("user");
        assertEquals("CUSTOMER", firstUser.get("role"));
        assertEquals("divya@gmail.com", firstUser.get("email"));
        Long createdId = ((Number) firstUser.get("id")).longValue();

        Map<String, Object> second = authService.socialLogin("FACEBOOK", "fb-id-202", "divya@gmail.com", "Divya Patel");
        assertNotNull(second.get("accessToken"));
        @SuppressWarnings("unchecked")
        Map<String, Object> secondUser = (Map<String, Object>) second.get("user");
        assertEquals(createdId, ((Number) secondUser.get("id")).longValue());
    }

    @Test
    void razorpayDummyCreateOrderAndVerifySuccessAndFailure() {
        Map<String, Object> reg = authService.registerWithEmail(
                "Kavita", "kavita@test.com", "9999955555", "Pass@123", null, null);
        String otp = (String) reg.get("sandboxOtp");
        Map<String, Object> verified = authService.verifyAccount("kavita@test.com", otp);
        @SuppressWarnings("unchecked")
        Long userId = ((Number) ((Map<String, Object>) verified.get("user")).get("id")).longValue();

        // Fail path
        cartService.addItem(userId, null, lastUnitVariant.getId(), 1, false, false, false, null);
        Map<String, Object> failCheckout = orderService.placeOrder(
                userId, null, "kavita@test.com", "9999955555",
                "Bengaluru 560001", "Bengaluru 560001", "560001",
                "STANDARD", false, null, "UPI", "idem-rzp-fail", null);
        Order failOrder = (Order) failCheckout.get("order");
        Map<String, Object> rpFailOrder = razorpayService.createOrder(userId, failOrder.getOrderNumber());
        assertEquals("dummy", rpFailOrder.get("mode"));
        Map<String, Object> failVerify = razorpayService.verifyPayment(
                userId, failOrder.getOrderNumber(),
                (String) rpFailOrder.get("orderId"), (String) rpFailOrder.get("dummyPaymentId"),
                "bad_sig", true);
        assertEquals(false, failVerify.get("success"));
        assertEquals("CANCELLED", failVerify.get("status"));
        assertEquals("FAILED", failVerify.get("paymentStatus"));

        // Success path (stock was restored on fail, so lastUnitVariant is available again)
        Map<String, Object> okCheckout = orderService.placeOrder(
                userId, null, "kavita@test.com", "9999955555",
                "Bengaluru 560001", "Bengaluru 560001", "560001",
                "STANDARD", false, null, "UPI", "idem-rzp-ok", null);
        Order okOrder = (Order) okCheckout.get("order");
        Map<String, Object> rpOkOrder = razorpayService.createOrder(userId, okOrder.getOrderNumber());
        Map<String, Object> okVerify = razorpayService.verifyPayment(
                userId, okOrder.getOrderNumber(),
                (String) rpOkOrder.get("orderId"), (String) rpOkOrder.get("dummyPaymentId"),
                (String) rpOkOrder.get("dummySignature"), false);
        assertEquals(true, okVerify.get("success"));
        assertEquals("CONFIRMED", okVerify.get("status"));
        assertEquals("PAID", okVerify.get("paymentStatus"));
    }
}
