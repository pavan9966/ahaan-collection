package com.ahaancollection.controller;

import com.ahaancollection.config.AppProperties;
import com.ahaancollection.entity.LoyaltyAccount;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.repository.LoyaltyAccountRepository;
import com.ahaancollection.security.CustomerAccessGuard;
import com.ahaancollection.security.UserPrincipal;
import com.ahaancollection.service.CartService;
import com.ahaancollection.service.LoyaltyReleaseService;
import com.ahaancollection.service.OrderService;
import com.ahaancollection.service.ShippingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private static final BigDecimal GIFT_WRAP_FEE = new BigDecimal("75.00");
    private static final BigDecimal EXPRESS_PRIORITY_FEE = new BigDecimal("200.00");

    private final OrderService orderService;
    private final CartService cartService;
    private final ShippingService shippingService;
    private final LoyaltyAccountRepository loyaltyRepo;
    private final LoyaltyReleaseService loyaltyReleaseService;
    private final AppProperties props;

    public CheckoutController(OrderService orderService, CartService cartService,
                              ShippingService shippingService, LoyaltyAccountRepository loyaltyRepo,
                              LoyaltyReleaseService loyaltyReleaseService, AppProperties props) {
        this.orderService = orderService;
        this.cartService = cartService;
        this.shippingService = shippingService;
        this.loyaltyRepo = loyaltyRepo;
        this.loyaltyReleaseService = loyaltyReleaseService;
        this.props = props;
    }

    @GetMapping("/preview")
    public ResponseEntity<?> preview(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @RequestParam(required = false) String pincode,
            @RequestParam(defaultValue = "UPI") String paymentMethod,
            @RequestParam(defaultValue = "STANDARD") String deliveryPreference,
            @RequestParam(defaultValue = "false") boolean giftWrap,
            @RequestParam(defaultValue = "false") boolean useLoyaltyPoints,
            @RequestParam(defaultValue = "false") boolean useStoreCredit
    ) {
        if (principal == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Please sign in or create an account before checkout.");
        }
        CustomerAccessGuard.requireCustomer(principal);
        loyaltyReleaseService.releaseEligibleLoyaltyPointsForUser(principal.getId());
        Map<String, Object> summary = new LinkedHashMap<>(cartService.getCartSummary(principal.getId(), sessionId));
        BigDecimal giftFee = giftWrap ? GIFT_WRAP_FEE : BigDecimal.ZERO;
        BigDecimal expressFee = "EXPRESS".equalsIgnoreCase(deliveryPreference) ? EXPRESS_PRIORITY_FEE : BigDecimal.ZERO;
        BigDecimal codFee = BigDecimal.ZERO;
        Map<String, Object> pincodeInfo = null;
        if (pincode != null && !pincode.isBlank()) {
            BigDecimal afterDiscount = ((BigDecimal) summary.get("subtotal")).subtract((BigDecimal) summary.get("discount")).max(BigDecimal.ZERO);
            pincodeInfo = shippingService.checkPincode(pincode, afterDiscount);
            if ("COD".equalsIgnoreCase(paymentMethod) && Boolean.TRUE.equals(pincodeInfo.get("codAvailable"))) {
                codFee = props.getCod().getFee();
            }
        }
        BigDecimal baseTotal = ((BigDecimal) summary.get("total")).add(giftFee).add(expressFee).add(codFee);

        LoyaltyAccount la = loyaltyRepo.findByUserId(principal.getId()).orElse(null);
        int availablePoints = la != null ? la.getPointsBalance() : 0;
        BigDecimal availableStoreCredit = la != null ? la.getStoreCreditBalance() : BigDecimal.ZERO;

        int pointsUsed = 0;
        BigDecimal loyaltyDiscount = BigDecimal.ZERO;
        BigDecimal storeCreditDiscount = BigDecimal.ZERO;
        if (la != null) {
            if (useLoyaltyPoints && availablePoints > 0 && baseTotal.compareTo(BigDecimal.ZERO) > 0) {
                int maxRedeemable = baseTotal.divide(BigDecimal.valueOf(2), 0, RoundingMode.DOWN).intValue();
                pointsUsed = Math.min(availablePoints, Math.max(1, maxRedeemable));
                loyaltyDiscount = BigDecimal.valueOf(pointsUsed).min(baseTotal);
            }
            BigDecimal afterLoyalty = baseTotal.subtract(loyaltyDiscount).max(BigDecimal.ZERO);
            if (useStoreCredit && availableStoreCredit.compareTo(BigDecimal.ZERO) > 0 && afterLoyalty.compareTo(BigDecimal.ZERO) > 0) {
                storeCreditDiscount = availableStoreCredit.min(afterLoyalty);
            }
        }

        summary.put("giftWrapFee", giftFee);
        summary.put("expressFee", expressFee);
        summary.put("codFee", codFee);
        summary.put("pincodeInfo", pincodeInfo);
        summary.put("availablePoints", availablePoints);
        summary.put("availableStoreCredit", availableStoreCredit);
        summary.put("loyaltyPointsUsed", pointsUsed);
        summary.put("loyaltyDiscount", loyaltyDiscount);
        summary.put("storeCreditDiscount", storeCreditDiscount);
        summary.put("total", baseTotal.subtract(loyaltyDiscount).subtract(storeCreditDiscount).max(BigDecimal.ZERO));
        return ResponseEntity.ok(summary);
    }

    @PostMapping
    public ResponseEntity<?> checkout(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @RequestBody Map<String, Object> req
    ) {
        if (principal == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Please sign in or create an account before checkout.");
        }
        CustomerAccessGuard.requireCustomer(principal);
        loyaltyReleaseService.releaseEligibleLoyaltyPointsForUser(principal.getId());
        return ResponseEntity.ok(orderService.placeOrder(
                principal.getId(),
                sessionId,
                (String) req.get("guestEmail"),
                (String) req.get("guestPhone"),
                (String) req.get("shippingAddressJson"),
                (String) req.get("billingAddressJson"),
                (String) req.get("pincode"),
                (String) req.getOrDefault("deliveryPreference", "STANDARD"),
                Boolean.parseBoolean(req.getOrDefault("giftWrap", false).toString()),
                (String) req.get("giftMessage"),
                (String) req.getOrDefault("paymentMethod", "UPI"),
                (String) req.get("idempotencyKey"),
                (String) req.get("captchaToken"),
                Boolean.parseBoolean(req.getOrDefault("useLoyaltyPoints", false).toString()),
                Boolean.parseBoolean(req.getOrDefault("useStoreCredit", false).toString())
        ));
    }

    @PostMapping("/payment-callback")
    public ResponseEntity<?> paymentCallback(@RequestBody Map<String, Object> req) {
        String orderNumber = (String) req.get("orderNumber");
        String ref = (String) req.get("gatewayReference");
        boolean success = Boolean.parseBoolean(req.getOrDefault("success", true).toString());
        String reason = (String) req.get("failureReason");
        return ResponseEntity.ok(orderService.confirmPayment(orderNumber, ref, success, reason));
    }
}
