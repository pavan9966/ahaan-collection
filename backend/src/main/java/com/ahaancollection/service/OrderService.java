package com.ahaancollection.service;

import com.ahaancollection.config.AppProperties;
import com.ahaancollection.entity.*;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.integration.CourierService;
import com.ahaancollection.integration.NotificationService;
import com.ahaancollection.integration.PaymentGateway;
import com.ahaancollection.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class OrderService {

    private static final BigDecimal GIFT_WRAP_FEE = new BigDecimal("75.00");
    private static final BigDecimal EXPRESS_PRIORITY_FEE = new BigDecimal("200.00");
    private static final BigDecimal FALL_PICO_FEE = new BigDecimal("199.00");
    private static final BigDecimal PETTICOAT_FEE = new BigDecimal("499.00");
    private static final BigDecimal STITCHING_FEE = new BigDecimal("799.00");

    private final OrderRepository orderRepo;
    private final OrderItemRepository orderItemRepo;
    private final CartRepository cartRepo;
    private final PaymentRepository paymentRepo;
    private final ShipmentRepository shipmentRepo;
    private final ReturnRefundRepository returnRepo;
    private final CouponRepository couponRepo;
    private final LoyaltyAccountRepository loyaltyRepo;
    private final LoyaltyTransactionRepository loyaltyTxRepo;
    private final InventoryService inventoryService;
    private final PromotionService promotionService;
    private final ShippingService shippingService;
    private final PaymentGateway paymentGateway;
    private final CourierService courierService;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final AppProperties props;

    public OrderService(OrderRepository orderRepo, OrderItemRepository orderItemRepo, CartRepository cartRepo,
                        PaymentRepository paymentRepo, ShipmentRepository shipmentRepo, ReturnRefundRepository returnRepo,
                        CouponRepository couponRepo, LoyaltyAccountRepository loyaltyRepo,
                        LoyaltyTransactionRepository loyaltyTxRepo,
                        InventoryService inventoryService, PromotionService promotionService,
                        ShippingService shippingService, PaymentGateway paymentGateway,
                        CourierService courierService, NotificationService notificationService,
                        AuditService auditService, AppProperties props) {
        this.orderRepo = orderRepo;
        this.orderItemRepo = orderItemRepo;
        this.cartRepo = cartRepo;
        this.paymentRepo = paymentRepo;
        this.shipmentRepo = shipmentRepo;
        this.returnRepo = returnRepo;
        this.couponRepo = couponRepo;
        this.loyaltyRepo = loyaltyRepo;
        this.loyaltyTxRepo = loyaltyTxRepo;
        this.inventoryService = inventoryService;
        this.promotionService = promotionService;
        this.shippingService = shippingService;
        this.paymentGateway = paymentGateway;
        this.courierService = courierService;
        this.notificationService = notificationService;
        this.auditService = auditService;
        this.props = props;
    }

    @Transactional
    public Map<String, Object> placeOrder(
            Long userId, String sessionId, String guestEmail, String guestPhone,
            String shippingAddressJson, String billingAddressJson, String pincode,
            String deliveryPreference, boolean giftWrap, String giftMessage,
            String paymentMethod, String idempotencyKey, String captchaToken
    ) {
        return placeOrder(userId, sessionId, guestEmail, guestPhone, shippingAddressJson, billingAddressJson,
                pincode, deliveryPreference, giftWrap, giftMessage, paymentMethod, idempotencyKey, captchaToken,
                false, false);
    }

    @Transactional
    public Map<String, Object> placeOrder(
            Long userId, String sessionId, String guestEmail, String guestPhone,
            String shippingAddressJson, String billingAddressJson, String pincode,
            String deliveryPreference, boolean giftWrap, String giftMessage,
            String paymentMethod, String idempotencyKey, String captchaToken,
            boolean useLoyaltyPoints, boolean useStoreCredit
    ) {
        auditService.verifyCaptchaIfEnabled(captchaToken);

        if (guestPhone != null && !guestPhone.isBlank() && !guestPhone.trim().matches("^[0-9]{10}$")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mobile number must be exactly 10 digits.");
        }

        // FR-8.6: Idempotency check prevents duplicate orders on retries/double-clicks
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            Optional<Order> existing = orderRepo.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return Map.of("order", existing.get(), "idempotentReplay", true);
            }
        }

        Cart cart = (userId != null ? cartRepo.findByUserId(userId) : cartRepo.findBySessionId(sessionId))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Your cart is empty."));
        if (cart.getItems().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Your cart is empty.");
        }

        Map<String, Object> pincodeInfo = shippingService.checkPincode(pincode, null);
        if (!Boolean.TRUE.equals(pincodeInfo.get("serviceable"))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Delivery is not available at pincode " + pincode);
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal gstAmount = BigDecimal.ZERO;
        BigDecimal addonFee = giftWrap ? GIFT_WRAP_FEE : BigDecimal.ZERO;
        int totalWeightGrams = 0;
        boolean hasCustomStitching = false;

        Order order = new Order();
        order.setOrderNumber("AHN-" + System.currentTimeMillis() + "-" + (100 + new Random().nextInt(900)));
        order.setUserId(userId);
        order.setGuestEmail(guestEmail);
        order.setGuestPhone(guestPhone);
        order.setShippingAddressJson(shippingAddressJson);
        order.setBillingAddressJson(billingAddressJson != null ? billingAddressJson : shippingAddressJson);
        order.setDeliveryPreference(deliveryPreference != null ? deliveryPreference : "STANDARD");
        order.setGiftWrap(giftWrap);
        order.setGiftMessage(giftMessage);
        order.setPaymentMethod(paymentMethod.toUpperCase());
        order.setIdempotencyKey(idempotencyKey);

        for (CartItem ci : cart.getItems()) {
            Variant v = ci.getVariant();
            BigDecimal lineTotal = v.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity()));
            subtotal = subtotal.add(lineTotal);
            totalWeightGrams += v.getWeightGrams() * ci.getQuantity();

            BigDecimal rate = (v.getProduct().getGstRate() != null && v.getProduct().getGstRate().compareTo(BigDecimal.ZERO) > 0)
                    ? v.getProduct().getGstRate() : new BigDecimal("5.00");
            BigDecimal divisor = BigDecimal.ONE.add(rate.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
            BigDecimal lineTax = lineTotal.subtract(lineTotal.divide(divisor, 2, RoundingMode.HALF_UP));
            gstAmount = gstAmount.add(lineTax);

            if (ci.isFallPicoSelected()) addonFee = addonFee.add(FALL_PICO_FEE.multiply(BigDecimal.valueOf(ci.getQuantity())));
            if (ci.isPetticoatSelected()) addonFee = addonFee.add(PETTICOAT_FEE.multiply(BigDecimal.valueOf(ci.getQuantity())));
            if (ci.isCustomStitchingSelected()) {
                addonFee = addonFee.add(STITCHING_FEE.multiply(BigDecimal.valueOf(ci.getQuantity())));
                hasCustomStitching = true;
            }

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setVariant(v);
            oi.setProductName(v.getProduct().getName());
            oi.setSku(v.getSku());
            oi.setSize(v.getSize());
            oi.setColour(v.getColour());
            oi.setQuantity(ci.getQuantity());
            oi.setUnitPrice(v.getPrice());
            oi.setTaxAmount(lineTax);
            oi.setFallPicoSelected(ci.isFallPicoSelected());
            oi.setPetticoatSelected(ci.isPetticoatSelected());
            oi.setCustomStitchingSelected(ci.isCustomStitchingSelected());
            oi.setStitchingNotes(ci.getStitchingNotes());
            // FR-9.5 & FR-12.3: Custom stitching, fall/pico altered, or final-sale items are non-returnable
            boolean itemReturnable = v.getProduct().isReturnable() && !v.getProduct().isFinalSale()
                    && !ci.isCustomStitchingSelected() && !ci.isFallPicoSelected();
            oi.setReturnable(itemReturnable);
            order.getItems().add(oi);
        }

        BigDecimal discount = BigDecimal.ZERO;
        boolean freeShippingCoupon = false;
        if (cart.getCouponCode() != null && !cart.getCouponCode().isBlank()) {
            Coupon coupon = promotionService.validateCoupon(cart.getCouponCode(), subtotal, userId);
            discount = promotionService.calculateDiscount(coupon, subtotal, cart.getItems());
            freeShippingCoupon = "FREE_SHIPPING".equals(coupon.getDiscountType());
            order.setCouponCode(coupon.getCode());
            coupon.setUsedCount(coupon.getUsedCount() + 1);
            couponRepo.save(coupon);
            if ("BUY_X_GET_Y".equalsIgnoreCase(coupon.getDiscountType()) && discount.compareTo(BigDecimal.ZERO) > 0) {
                order.getItems().forEach(oi -> oi.setReturnable(false));
                order.getItems().stream()
                        .min(java.util.Comparator.comparing(OrderItem::getUnitPrice))
                        .ifPresent(freeItem -> freeItem.setBogoFree(true));
            }
        }

        BigDecimal afterDiscount = subtotal.subtract(discount).max(BigDecimal.ZERO);
        BigDecimal shippingFee = freeShippingCoupon ? BigDecimal.ZERO
                : shippingService.calculateShippingFee(pincode, totalWeightGrams, afterDiscount);
        BigDecimal expressFee = "EXPRESS".equalsIgnoreCase(deliveryPreference) ? EXPRESS_PRIORITY_FEE : BigDecimal.ZERO;

        boolean isCod = "COD".equalsIgnoreCase(paymentMethod);
        BigDecimal codFee = BigDecimal.ZERO;
        if (isCod) {
            Map<String, Object> codCheck = shippingService.checkPincode(pincode, afterDiscount);
            if (!Boolean.TRUE.equals(codCheck.get("codAvailable"))) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Cash on Delivery is not eligible for this pincode or order value.");
            }
            codFee = props.getCod().getFee();
        }

        if ("EMI".equalsIgnoreCase(paymentMethod) && afterDiscount.compareTo(new BigDecimal("3000")) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "EMI / Pay-Later is available on orders above Rs. 3,000.");
        }

        BigDecimal preWalletTotal = afterDiscount.add(addonFee).add(shippingFee).add(expressFee).add(codFee).max(BigDecimal.ZERO);

        int pointsUsed = 0;
        BigDecimal loyaltyDiscount = BigDecimal.ZERO;
        BigDecimal storeCreditUsed = BigDecimal.ZERO;
        if (userId != null && (useLoyaltyPoints || useStoreCredit)) {
            LoyaltyAccount la = loyaltyRepo.findByUserId(userId).orElse(null);
            if (la != null) {
                if (useLoyaltyPoints && la.getPointsBalance() > 0 && preWalletTotal.compareTo(BigDecimal.ZERO) > 0) {
                    int maxRedeemable = preWalletTotal.divide(BigDecimal.valueOf(2), 0, RoundingMode.DOWN).intValue();
                    pointsUsed = Math.min(la.getPointsBalance(), Math.max(1, maxRedeemable));
                    loyaltyDiscount = BigDecimal.valueOf(pointsUsed).min(preWalletTotal);
                    la.setPointsBalance(la.getPointsBalance() - pointsUsed);
                    LoyaltyTransaction tx = new LoyaltyTransaction();
                    tx.setLoyaltyAccountId(la.getId());
                    tx.setPointsDelta(-pointsUsed);
                    tx.setDescription("Redeemed on order " + order.getOrderNumber());
                    loyaltyTxRepo.save(tx);
                }
                BigDecimal afterLoyalty = preWalletTotal.subtract(loyaltyDiscount).max(BigDecimal.ZERO);
                if (useStoreCredit && la.getStoreCreditBalance().compareTo(BigDecimal.ZERO) > 0 && afterLoyalty.compareTo(BigDecimal.ZERO) > 0) {
                    storeCreditUsed = la.getStoreCreditBalance().min(afterLoyalty);
                    la.setStoreCreditBalance(la.getStoreCreditBalance().subtract(storeCreditUsed));
                    LoyaltyTransaction tx = new LoyaltyTransaction();
                    tx.setLoyaltyAccountId(la.getId());
                    tx.setCreditDelta(storeCreditUsed.negate());
                    tx.setDescription("Store credit applied on order " + order.getOrderNumber());
                    loyaltyTxRepo.save(tx);
                }
                loyaltyRepo.save(la);
            }
        }

        BigDecimal grandTotal = preWalletTotal.subtract(loyaltyDiscount).subtract(storeCreditUsed).max(BigDecimal.ZERO);
        order.setSubtotal(subtotal);
        order.setDiscountAmount(discount);
        order.setShippingFee(shippingFee);
        order.setExpressFee(expressFee);
        order.setCodFee(codFee);
        order.setAddonFee(addonFee);
        order.setLoyaltyPointsUsed(pointsUsed);
        order.setLoyaltyDiscountAmount(loyaltyDiscount);
        order.setStoreCreditUsed(storeCreditUsed);
        order.setGstAmount(gstAmount);
        order.setTotalAmount(grandTotal);
        order.setHasCustomStitching(hasCustomStitching);

        int baseDays = (int) pincodeInfo.getOrDefault("estimatedDays", 4);
        order.setEstimatedDeliveryDate(LocalDate.now().plusDays(baseDays + (hasCustomStitching ? 6 : 0)));

        order = orderRepo.save(order);

        // FR-13.9: Reserve stock immediately to prevent overselling last unit
        for (OrderItem oi : order.getItems()) {
            inventoryService.reserveForCheckout(oi.getVariant().getId(), cart.getId(), order.getId(), oi.getQuantity());
        }

        if (isCod) {
            // BR-2: COD order confirmed, stock committed, and cart cleared
            cart.getItems().clear();
            cart.setCouponCode(null);
            cartRepo.save(cart);

            order.setStatus("CONFIRMED");
            order.setPaymentStatus("PENDING");
            orderRepo.save(order);
            inventoryService.commitReservationForOrder(order.getId());
            sendOrderConfirmation(order);
            return Map.of("order", order, "paymentRequired", false);
        }

        // Initiate PCI DSS compliant gateway flow
        String email = guestEmail != null ? guestEmail : "";
        PaymentGateway.PaymentInitResponse gw = paymentGateway.initiatePayment(
                order.getOrderNumber(), order.getTotalAmount(), paymentMethod, email);

        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setGatewayProvider(gw.gatewayProvider());
        payment.setGatewayReference(gw.gatewayReference());
        payment.setMethod(order.getPaymentMethod());
        payment.setAmount(order.getTotalAmount());
        payment.setStatus("INITIATED");
        paymentRepo.save(payment);

        return Map.of(
                "order", order,
                "paymentRequired", true,
                "gateway", gw
        );
    }

    @Transactional
    public Order confirmPayment(String orderNumber, String gatewayReference, boolean success, String failureReason) {
        Order order = orderRepo.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found."));

        Payment payment = paymentRepo.findByGatewayReference(gatewayReference)
                .orElseGet(() -> paymentRepo.findByOrderId(order.getId()).stream().findFirst().orElse(null));

        if (success) {
            if ("PAID".equals(order.getPaymentStatus())) {
                return order; // Idempotent webhook/callback handling
            }
            order.setPaymentStatus("PAID");
            order.setStatus("CONFIRMED");
            orderRepo.save(order);
            if (payment != null) {
                payment.setStatus("SUCCESS");
                paymentRepo.save(payment);
            }
            inventoryService.commitReservationForOrder(order.getId());
            if (order.getUserId() != null) {
                cartRepo.findByUserId(order.getUserId()).ifPresent(c -> {
                    c.getItems().clear();
                    c.setCouponCode(null);
                    cartRepo.save(c);
                });
            }
            recordPendingLoyaltyPoints(order);
            sendOrderConfirmation(order);
        } else {
            order.setPaymentStatus("FAILED");
            order.setStatus("CANCELLED");
            order.setCancelledBy("PAYMENT_FAILED");
            orderRepo.save(order);
            if (payment != null) {
                payment.setStatus("FAILED");
                payment.setFailureReason(failureReason);
                paymentRepo.save(payment);
            }
            inventoryService.releaseReservationsForOrder(order.getId());
        }
        return order;
    }

    @Transactional
    public Order cancelOrder(String orderNumber, Long userId, boolean isAdmin) {
        Order order = orderRepo.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found."));
        if (!isAdmin && (order.getUserId() == null || !order.getUserId().equals(userId))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot cancel this order.");
        }
        if (!List.of("PLACED", "CONFIRMED", "PACKED").contains(order.getStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Order can only be cancelled before it is shipped.");
        }

        boolean wasConfirmed = List.of("CONFIRMED", "PACKED").contains(order.getStatus());
        order.setStatus("CANCELLED");
        order.setCancelledBy(isAdmin ? "ADMIN" : "CUSTOMER");
        order.setLoyaltyPointsEarned(0);
        orderRepo.save(order);

        if (wasConfirmed) {
            for (OrderItem oi : order.getItems()) {
                inventoryService.restoreStock(oi.getVariant().getId(), oi.getQuantity());
            }
        } else {
            inventoryService.releaseReservationsForOrder(order.getId());
        }

        if ("PAID".equals(order.getPaymentStatus())) {
            paymentRepo.findByOrderId(order.getId()).stream()
                    .filter(p -> "SUCCESS".equals(p.getStatus()))
                    .findFirst()
                    .ifPresent(p -> {
                        paymentGateway.issueRefund(p.getGatewayReference(), order.getTotalAmount());
                        order.setPaymentStatus("REFUNDED");
                        orderRepo.save(order);
                    });
        }

        notificationService.sendEmail(order.getUserId(), order.getGuestEmail(), "ORDER_CANCELLED",
                "Order " + order.getOrderNumber() + " Cancelled",
                "Your order " + order.getOrderNumber() + " has been cancelled. Any prepaid amount will be refunded.");
        return order;
    }

    @Transactional
    public ReturnRefund requestReturn(Long userId, Long orderItemId, String requestType, String reason, String photoUrlsJson) {
        return requestReturn(userId, orderItemId, requestType, reason, photoUrlsJson, null, null);
    }

    @Transactional
    public ReturnRefund requestReturn(Long userId, Long orderItemId, String requestType, String reason, String photoUrlsJson, String refundMethod) {
        return requestReturn(userId, orderItemId, requestType, reason, photoUrlsJson, refundMethod, null);
    }

    @Transactional
    public ReturnRefund requestReturn(Long userId, Long orderItemId, String requestType, String reason, String photoUrlsJson, String refundMethod, Integer returnQuantity) {
        OrderItem item = orderItemRepo.findById(orderItemId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order item not found."));
        Order order = item.getOrder();
        if (order.getUserId() == null || !order.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Access denied.");
        }
        if (!"DELIVERED".equals(order.getStatus()) && !"PARTIALLY_RETURNED".equals(order.getStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Returns can only be requested after delivery.");
        }
        Coupon appliedCoupon = (order.getCouponCode() != null && !order.getCouponCode().isBlank())
                ? couponRepo.findByCodeIgnoreCase(order.getCouponCode()).orElse(null)
                : null;

        if ((appliedCoupon != null && "BUY_X_GET_Y".equalsIgnoreCase(appliedCoupon.getDiscountType())) || item.isBogoFree()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Buy One Get One (BOGO) offers are final sale; return and refund requests are void by default.");
        }

        if (!item.isReturnable()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This item is non-returnable (custom stitching, altered saree, or final sale).");
        }
        List<ReturnRefund> existingReturns = returnRepo.findByOrderItemId(orderItemId);
        boolean hasActiveOrCompletedReturn = existingReturns.stream().anyMatch(r ->
                !"REJECTED".equalsIgnoreCase(r.getStatus()));
        if (hasActiveOrCompletedReturn) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A return request already exists for this item.");
        }

        int qtyToReturn = (returnQuantity != null && returnQuantity > 0) ? returnQuantity : item.getQuantity();
        if (qtyToReturn > item.getQuantity()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Return quantity cannot exceed purchased quantity.");
        }

        LocalDateTime deliveredRef = order.getDeliveredAt() != null ? order.getDeliveredAt() : order.getUpdatedAt();
        if (deliveredRef.plusDays(7).isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Return window closed (7 days from delivery).");
        }

        boolean isSizeOrFit = reason != null && (reason.toLowerCase().contains("size") || reason.toLowerCase().contains("fit"));
        boolean hasPhoto = photoUrlsJson != null && !photoUrlsJson.isBlank() && !"[]".equals(photoUrlsJson.trim());
        if (!isSizeOrFit && !hasPhoto) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please upload at least one photo for this return reason.");
        }

        boolean isCod = "COD".equalsIgnoreCase(order.getPaymentMethod());
        String effectiveRefundMethod;
        if (isCod) {
            if (refundMethod != null && !refundMethod.isBlank() && !"STORE_CREDIT".equalsIgnoreCase(refundMethod.trim())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Refunds for COD orders are issued only as Store Credit.");
            }
            effectiveRefundMethod = "STORE_CREDIT";
        } else {
            effectiveRefundMethod = (refundMethod == null || refundMethod.isBlank())
                    ? "ORIGINAL_SOURCE"
                    : refundMethod.trim().toUpperCase();
            if (!"ORIGINAL_SOURCE".equals(effectiveRefundMethod) && !"STORE_CREDIT".equals(effectiveRefundMethod)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid refund method. Choose ORIGINAL_SOURCE or STORE_CREDIT.");
            }
        }

        RefundBreakdown breakdown = computeRefundBreakdown(order, item, qtyToReturn, null);

        ReturnRefund rr = new ReturnRefund();
        rr.setOrderItemId(orderItemId);
        rr.setRequestType(requestType != null ? requestType : "RETURN");
        rr.setReason(reason);
        rr.setPhotoUrlsJson(photoUrlsJson);
        rr.setReturnQuantity(qtyToReturn);
        rr.setGrossAmount(breakdown.grossAmount());
        rr.setCouponDeduction(breakdown.couponDeduction());
        rr.setRefundAmount(breakdown.refundAmount());
        rr.setRefundMethod(effectiveRefundMethod);
        rr.setStatus("PENDING");
        ReturnRefund saved = returnRepo.save(rr);
        syncReturnInternalNote(order, "Return request raised");
        recomputeOrderReturnStatus(order);
        return saved;
    }

    @Transactional
    public Order updateOrderStatusByAdmin(String orderNumber, String newStatus, String internalNotes) {
        Order order = orderRepo.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found."));
        if ("CANCELLED".equals(order.getStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cancelled orders are locked and cannot be modified.");
        }
        if ("DELIVERED".equals(order.getStatus()) || "PARTIALLY_RETURNED".equals(order.getStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Delivered orders cannot be modified; only item-level returns are permitted.");
        }
        if ("RETURNED".equals(order.getStatus()) || "RETURNED_APPROVED".equals(order.getStatus()) || "REFUNDED".equals(order.getStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Returned or refunded orders are locked and cannot be modified.");
        }

        String effectiveStatus = newStatus;
        if ("RETURN_REQUESTED".equals(order.getStatus())) {
            if (!"RETURN_APPROVED".equals(newStatus) && !"RETURNED_APPROVED".equals(newStatus) && !"RETURNED".equals(newStatus)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Return-requested orders are locked for fulfillment. Only Return Approval is allowed.");
            }
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    for (ReturnRefund rr : returnRepo.findByOrderItemId(item.getId())) {
                        if ("PENDING".equals(rr.getStatus()) || "REQUESTED".equals(rr.getStatus())) {
                            rr.setStatus("APPROVED");
                            returnRepo.save(rr);
                        }
                    }
                }
            }
            syncReturnInternalNote(order, "Return approved");
            recomputeOrderReturnStatus(order);
            effectiveStatus = order.getStatus();
        } else {
            order.setStatus(effectiveStatus);
            if ("DELIVERED".equals(effectiveStatus)) {
                if (order.getDeliveredAt() == null) {
                    order.setDeliveredAt(LocalDateTime.now());
                }
                if (!order.isLoyaltyPointsCredited() && order.getLoyaltyPointsEarned() == 0) {
                    int earned = order.getTotalAmount() != null
                            ? order.getTotalAmount().divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN).intValue()
                            : 0;
                    order.setLoyaltyPointsEarned(earned);
                }
            }
            if (internalNotes != null) order.setInternalNotes(internalNotes);
            orderRepo.save(order);
        }

        if ("SHIPPED".equals(effectiveStatus) && shipmentRepo.findByOrderId(order.getId()).isEmpty()) {
            CourierService.ShipmentLabel label = courierService.createShipment(order.getOrderNumber(), "560001", 500);
            Shipment shipment = new Shipment();
            shipment.setOrderId(order.getId());
            shipment.setCourierName(label.courierName());
            shipment.setTrackingNumber(label.trackingNumber());
            shipment.setTrackingUrl(label.trackingUrl());
            shipment.setLabelUrl(label.labelUrl());
            shipment.setPickupScheduledAt(label.pickupScheduledAt());
            shipment.setStatus("SHIPPED");
            shipmentRepo.save(shipment);
        }

        auditService.log("UPDATE_ORDER_STATUS", "Order", orderNumber, "Status -> " + effectiveStatus);
        notificationService.sendEmail(order.getUserId(), order.getGuestEmail(), "ORDER_" + effectiveStatus,
                "Order " + orderNumber + " Update: " + effectiveStatus,
                "Your Ahaan Collection order " + orderNumber + " is now " + effectiveStatus + ".");
        return order;
    }

    @Transactional
    public ReturnRefund processReturnByAdmin(Long returnId, String status, String refundMethod, BigDecimal refundAmount, String adminNotes) {
        ReturnRefund rr = returnRepo.findById(returnId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Return request not found."));
        String currentStatus = rr.getStatus();
        if ("APPROVED_REFUNDED_TO_SOURCE".equals(currentStatus)
                || "APPROVED_REFUNDED_TO_STORE_CREDIT".equals(currentStatus)
                || "REFUNDED".equals(currentStatus)
                || "REJECTED".equals(currentStatus)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This return request has already been finalized.");
        }

        OrderItem item = orderItemRepo.findById(rr.getOrderItemId()).orElse(null);
        Order order = item != null ? item.getOrder() : null;

        if ("APPROVED".equals(status)) {
            if (!"PENDING".equals(currentStatus) && !"REQUESTED".equals(currentStatus)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Only pending return requests can be approved.");
            }
            rr.setStatus("APPROVED");
            if (refundMethod != null && !refundMethod.isBlank()) rr.setRefundMethod(refundMethod);
            if (refundAmount != null) rr.setRefundAmount(refundAmount);
            if (adminNotes != null) rr.setAdminNotes(adminNotes);
            returnRepo.save(rr);
            if (order != null) {
                syncReturnInternalNote(order, "Return approved");
                recomputeOrderReturnStatus(order);
            }
        } else if ("APPROVED_REFUNDED_TO_SOURCE".equals(status)
                || "APPROVED_REFUNDED_TO_STORE_CREDIT".equals(status)
                || "REFUNDED".equals(status)) {
            if (!"APPROVED".equals(currentStatus)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Return must be approved before initiating a refund.");
            }
            String effectiveMethod;
            if ("APPROVED_REFUNDED_TO_STORE_CREDIT".equals(status)) {
                effectiveMethod = "STORE_CREDIT";
            } else if ("APPROVED_REFUNDED_TO_SOURCE".equals(status)) {
                effectiveMethod = "ORIGINAL_SOURCE";
            } else if (refundMethod != null && !refundMethod.isBlank()) {
                effectiveMethod = refundMethod.trim().toUpperCase();
            } else {
                effectiveMethod = rr.getRefundMethod() != null ? rr.getRefundMethod() : "ORIGINAL_SOURCE";
            }

            if (order != null && "COD".equalsIgnoreCase(order.getPaymentMethod()) && !"STORE_CREDIT".equals(effectiveMethod)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Refunds for COD orders can only be issued as Store Credit.");
            }

            String finalStatus = "STORE_CREDIT".equals(effectiveMethod)
                    ? "APPROVED_REFUNDED_TO_STORE_CREDIT"
                    : "APPROVED_REFUNDED_TO_SOURCE";
            rr.setStatus(finalStatus);
            rr.setRefundMethod(effectiveMethod);
            if (refundAmount != null) rr.setRefundAmount(refundAmount);
            if (order != null && order.getTotalAmount() != null && rr.getRefundAmount() != null) {
                BigDecimal otherRefunded = calculateOrderRefundedAmount(order, rr.getId());
                BigDecimal maxAllowed = order.getTotalAmount().subtract(otherRefunded).max(BigDecimal.ZERO);
                if (rr.getRefundAmount().compareTo(maxAllowed) > 0) {
                    rr.setRefundAmount(maxAllowed);
                }
            }
            if (adminNotes != null) rr.setAdminNotes(adminNotes);
            returnRepo.save(rr);

            if (item != null) {
                int restoreQty = rr.getReturnQuantity() != null && rr.getReturnQuantity() > 0
                        ? rr.getReturnQuantity()
                        : item.getQuantity();
                inventoryService.restoreStock(item.getVariant().getId(), restoreQty);
            }
            if (order != null) {
                syncReturnInternalNote(order, "Return approved & refunded");
                recomputeOrderReturnStatus(order);
                voidLoyaltyPointsForReturn(order, item, rr);
                if ("STORE_CREDIT".equals(effectiveMethod) && order.getUserId() != null) {
                    LoyaltyAccount la = loyaltyRepo.findByUserId(order.getUserId()).orElseGet(() -> {
                        LoyaltyAccount created = new LoyaltyAccount();
                        created.setUserId(order.getUserId());
                        return created;
                    });
                    la.setStoreCreditBalance(la.getStoreCreditBalance().add(rr.getRefundAmount()));
                    loyaltyRepo.save(la);
                }
            }
        } else if ("REJECTED".equals(status)) {
            rr.setStatus("REJECTED");
            if (adminNotes != null) rr.setAdminNotes(adminNotes);
            returnRepo.save(rr);
            if (order != null) {
                syncReturnInternalNote(order, "Return rejected");
                recomputeOrderReturnStatus(order);
            }
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported return status transition: " + status);
        }

        auditService.log("PROCESS_RETURN", "ReturnRefund", String.valueOf(returnId), "Status -> " + rr.getStatus());
        return rr;
    }

    private void syncReturnInternalNote(Order order, String lifecycleNote) {
        if (order == null) return;
        String current = order.getInternalNotes() != null ? order.getInternalNotes().trim() : "";
        if (current.isEmpty()
                || "Return request raised".equalsIgnoreCase(current)
                || "Return approved".equalsIgnoreCase(current)
                || "Return approved & refunded".equalsIgnoreCase(current)
                || "Return rejected".equalsIgnoreCase(current)) {
            order.setInternalNotes(lifecycleNote);
        }
    }

    public void recomputeOrderReturnStatus(Order order) {
        if (order == null || order.getItems() == null || order.getItems().isEmpty()) return;
        int totalItems = order.getItems().size();
        int pendingCount = 0;
        int approvedCount = 0;
        int refundedCount = 0;
        int unreturnedCount = 0;

        for (OrderItem item : order.getItems()) {
            List<ReturnRefund> returns = returnRepo.findByOrderItemId(item.getId());
            if (returns.isEmpty()) {
                unreturnedCount++;
                continue;
            }
            ReturnRefund latest = returns.get(returns.size() - 1);
            String rs = latest.getStatus();
            if ("PENDING".equals(rs) || "REQUESTED".equals(rs)) {
                pendingCount++;
            } else if ("APPROVED".equals(rs)) {
                approvedCount++;
            } else if ("APPROVED_REFUNDED_TO_SOURCE".equals(rs)
                    || "APPROVED_REFUNDED_TO_STORE_CREDIT".equals(rs)
                    || "REFUNDED".equals(rs)) {
                refundedCount++;
            } else {
                unreturnedCount++;
            }
        }

        if (pendingCount == 0 && approvedCount == 0 && refundedCount == 0) {
            if ("RETURN_REQUESTED".equals(order.getStatus())
                    || "PARTIALLY_RETURNED".equals(order.getStatus())
                    || "RETURNED".equals(order.getStatus())
                    || "REFUNDED".equals(order.getStatus())) {
                order.setStatus("DELIVERED");
            }
        } else if (unreturnedCount > 0) {
            order.setStatus("PARTIALLY_RETURNED");
            if (refundedCount > 0 && "PAID".equals(order.getPaymentStatus())) {
                order.setPaymentStatus("PARTIALLY_REFUNDED");
            }
        } else if (pendingCount > 0) {
            order.setStatus("RETURN_REQUESTED");
        } else if (approvedCount > 0) {
            order.setStatus("RETURNED");
        } else if (refundedCount == totalItems) {
            order.setStatus("REFUNDED");
            order.setPaymentStatus("REFUNDED");
        }
        orderRepo.save(order);
    }

    public void populateItemReturnMetadata(Order order) {
        if (order == null || order.getItems() == null) return;
        String summaryReturnStatus = null;
        String summaryRefundMethod = null;
        BigDecimal totalRefunded = BigDecimal.ZERO;
        BigDecimal pendingRefund = BigDecimal.ZERO;
        boolean hasBogoItem = false;
        for (OrderItem item : order.getItems()) {
            if (item.isBogoFree()) hasBogoItem = true;
            List<ReturnRefund> returns = returnRepo.findByOrderItemId(item.getId());
            if (!returns.isEmpty()) {
                ReturnRefund latest = returns.get(returns.size() - 1);
                String rs = latest.getStatus();
                if (("PENDING".equals(rs) || "REQUESTED".equals(rs) || "APPROVED".equals(rs))
                        && (order.getCouponCode() != null && !order.getCouponCode().isBlank()
                            || (order.getDiscountAmount() != null && order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0))) {
                    int qty = latest.getReturnQuantity() != null ? latest.getReturnQuantity() : item.getQuantity();
                    RefundBreakdown recalc = computeRefundBreakdown(order, item, qty, latest.getId());
                    boolean needsUpdate = latest.getRefundAmount() == null
                            || latest.getRefundAmount().compareTo(recalc.refundAmount()) != 0
                            || latest.getCouponDeduction() == null
                            || latest.getCouponDeduction().compareTo(recalc.couponDeduction()) != 0;
                    if (needsUpdate) {
                        latest.setGrossAmount(recalc.grossAmount());
                        latest.setCouponDeduction(recalc.couponDeduction());
                        latest.setRefundAmount(recalc.refundAmount());
                        returnRepo.save(latest);
                    }
                }
                item.setReturnId(latest.getId());
                item.setReturnStatus(rs);
                item.setReturnRefundMethod(latest.getRefundMethod());
                item.setReturnQuantity(latest.getReturnQuantity() != null ? latest.getReturnQuantity() : item.getQuantity());
                item.setRefundAmount(latest.getRefundAmount());
                BigDecimal gross = latest.getGrossAmount() != null
                        ? latest.getGrossAmount()
                        : item.getUnitPrice().multiply(BigDecimal.valueOf(item.getReturnQuantity()));
                item.setGrossRefundAmount(gross);
                item.setCouponDeduction(latest.getCouponDeduction() != null
                        ? latest.getCouponDeduction()
                        : gross.subtract(latest.getRefundAmount() != null ? latest.getRefundAmount() : BigDecimal.ZERO).max(BigDecimal.ZERO));
                if ("APPROVED_REFUNDED_TO_SOURCE".equals(rs)
                        || "APPROVED_REFUNDED_TO_STORE_CREDIT".equals(rs)
                        || "REFUNDED".equals(rs)) {
                    totalRefunded = totalRefunded.add(latest.getRefundAmount() != null ? latest.getRefundAmount() : BigDecimal.ZERO);
                } else if ("PENDING".equals(rs) || "REQUESTED".equals(rs) || "APPROVED".equals(rs)) {
                    pendingRefund = pendingRefund.add(latest.getRefundAmount() != null ? latest.getRefundAmount() : BigDecimal.ZERO);
                }
                if ("PENDING".equals(rs) || "REQUESTED".equals(rs)) {
                    item.setItemStatus("RETURN_REQUESTED");
                } else if ("APPROVED".equals(rs)) {
                    item.setItemStatus("RETURN_APPROVED");
                } else if ("APPROVED_REFUNDED_TO_SOURCE".equals(rs)
                        || "APPROVED_REFUNDED_TO_STORE_CREDIT".equals(rs)
                        || "REFUNDED".equals(rs)) {
                    item.setItemStatus("REFUNDED");
                } else if ("REJECTED".equals(rs)) {
                    item.setItemStatus("RETURN_REJECTED");
                } else {
                    item.setItemStatus(order.getStatus());
                }
                if (summaryReturnStatus == null || !"REJECTED".equals(rs)) {
                    summaryReturnStatus = rs;
                    summaryRefundMethod = latest.getRefundMethod();
                }
            } else {
                String baseStatus = "PARTIALLY_RETURNED".equals(order.getStatus())
                        || "RETURN_REQUESTED".equals(order.getStatus())
                        || "RETURNED".equals(order.getStatus())
                        || "REFUNDED".equals(order.getStatus())
                        ? "DELIVERED"
                        : order.getStatus();
                item.setItemStatus(baseStatus);
            }
        }
        order.setReturnStatus(summaryReturnStatus);
        order.setReturnRefundMethod(summaryRefundMethod);
        order.setRefundedAmount(totalRefunded);
        order.setPendingRefundAmount(pendingRefund);

        Coupon appliedCoupon = (order.getCouponCode() != null && !order.getCouponCode().isBlank())
                ? couponRepo.findByCodeIgnoreCase(order.getCouponCode()).orElse(null)
                : null;
        if (appliedCoupon != null) {
            order.setCouponDiscountType(appliedCoupon.getDiscountType());
            order.setCouponDiscountValue(appliedCoupon.getDiscountValue());
            order.setCouponMinOrderValue(appliedCoupon.getMinOrderValue());
            order.setBogoOrder(hasBogoItem || "BUY_X_GET_Y".equalsIgnoreCase(appliedCoupon.getDiscountType()));
        } else {
            order.setBogoOrder(hasBogoItem);
        }
    }

    private record RefundBreakdown(BigDecimal grossAmount, BigDecimal couponDeduction, BigDecimal refundAmount) {}

    private RefundBreakdown computeRefundBreakdown(Order order, OrderItem item, int qtyToReturn, Long excludeReturnId) {
        BigDecimal itemGross = item.getUnitPrice().multiply(BigDecimal.valueOf(qtyToReturn));
        BigDecimal couponDeduction = BigDecimal.ZERO;

        Coupon appliedCoupon = (order.getCouponCode() != null && !order.getCouponCode().isBlank())
                ? couponRepo.findByCodeIgnoreCase(order.getCouponCode()).orElse(null)
                : null;

        BigDecimal alreadyReturnedGross = calculateOrderReturnedGross(order, excludeReturnId);
        BigDecimal retainedSubtotal = (order.getSubtotal() != null ? order.getSubtotal() : BigDecimal.ZERO)
                .subtract(alreadyReturnedGross.add(itemGross))
                .max(BigDecimal.ZERO);
        BigDecimal minOrderVal = (appliedCoupon != null && appliedCoupon.getMinOrderValue() != null)
                ? appliedCoupon.getMinOrderValue()
                : BigDecimal.ZERO;
        boolean minCartBroken = minOrderVal.compareTo(BigDecimal.ZERO) > 0
                && retainedSubtotal.compareTo(minOrderVal) < 0;

        if (minCartBroken) {
            if (order.getDiscountAmount() != null && order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal alreadyDeducted = calculateOrderCouponDeducted(order, excludeReturnId);
                couponDeduction = order.getDiscountAmount()
                        .subtract(alreadyDeducted)
                        .max(BigDecimal.ZERO)
                        .min(itemGross);
            }
        } else {
            if (appliedCoupon != null
                    && "PERCENTAGE".equalsIgnoreCase(appliedCoupon.getDiscountType())
                    && appliedCoupon.getDiscountValue() != null
                    && appliedCoupon.getMaxDiscountAmount() == null) {
                couponDeduction = itemGross
                        .multiply(appliedCoupon.getDiscountValue())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            } else if (order.getSubtotal() != null
                    && order.getSubtotal().compareTo(BigDecimal.ZERO) > 0
                    && order.getDiscountAmount() != null
                    && order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                couponDeduction = order.getDiscountAmount()
                        .multiply(itemGross)
                        .divide(order.getSubtotal(), 2, RoundingMode.HALF_UP);
            }
        }

        if (order.getSubtotal() != null
                && order.getSubtotal().compareTo(BigDecimal.ZERO) > 0
                && order.getLoyaltyDiscountAmount() != null
                && order.getLoyaltyDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal loyaltyShare = order.getLoyaltyDiscountAmount()
                    .multiply(itemGross)
                    .divide(order.getSubtotal(), 2, RoundingMode.HALF_UP);
            couponDeduction = couponDeduction.add(loyaltyShare);
        }

        BigDecimal refundAmount = itemGross.subtract(couponDeduction).max(BigDecimal.ZERO);
        BigDecimal alreadyRefunded = calculateOrderRefundedAmount(order, excludeReturnId);
        BigDecimal remainingRefundable = order.getTotalAmount() != null
                ? order.getTotalAmount().subtract(alreadyRefunded).max(BigDecimal.ZERO)
                : refundAmount;
        refundAmount = refundAmount.min(remainingRefundable);
        return new RefundBreakdown(itemGross, couponDeduction, refundAmount);
    }

    private BigDecimal calculateOrderReturnedGross(Order order, Long excludeReturnId) {
        if (order == null || order.getItems() == null) return BigDecimal.ZERO;
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderItem oi : order.getItems()) {
            for (ReturnRefund existing : returnRepo.findByOrderItemId(oi.getId())) {
                if (excludeReturnId != null && excludeReturnId.equals(existing.getId())) continue;
                if (!"REJECTED".equalsIgnoreCase(existing.getStatus())) {
                    BigDecimal gross = existing.getGrossAmount() != null
                            ? existing.getGrossAmount()
                            : oi.getUnitPrice().multiply(BigDecimal.valueOf(
                                    existing.getReturnQuantity() != null ? existing.getReturnQuantity() : oi.getQuantity()));
                    sum = sum.add(gross);
                }
            }
        }
        return sum;
    }

    private BigDecimal calculateOrderCouponDeducted(Order order, Long excludeReturnId) {
        if (order == null || order.getItems() == null) return BigDecimal.ZERO;
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderItem oi : order.getItems()) {
            for (ReturnRefund existing : returnRepo.findByOrderItemId(oi.getId())) {
                if (excludeReturnId != null && excludeReturnId.equals(existing.getId())) continue;
                if (!"REJECTED".equalsIgnoreCase(existing.getStatus()) && existing.getCouponDeduction() != null) {
                    sum = sum.add(existing.getCouponDeduction());
                }
            }
        }
        return sum;
    }

    private BigDecimal calculateOrderRefundedAmount(Order order, Long excludeReturnId) {
        if (order == null || order.getItems() == null) return BigDecimal.ZERO;
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderItem oi : order.getItems()) {
            for (ReturnRefund existing : returnRepo.findByOrderItemId(oi.getId())) {
                if (excludeReturnId != null && excludeReturnId.equals(existing.getId())) continue;
                String rs = existing.getStatus();
                if ("APPROVED_REFUNDED_TO_SOURCE".equals(rs)
                        || "APPROVED_REFUNDED_TO_STORE_CREDIT".equals(rs)
                        || "REFUNDED".equals(rs)) {
                    if (existing.getRefundAmount() != null) {
                        sum = sum.add(existing.getRefundAmount());
                    }
                }
            }
        }
        return sum;
    }

    public BigDecimal calculateCustomerLifetimeValue(Long userId) {
        if (userId == null) return BigDecimal.ZERO;
        List<Order> userOrders = orderRepo.findByUserIdOrderByCreatedAtDesc(userId);
        BigDecimal totalLtv = BigDecimal.ZERO;
        for (Order o : userOrders) {
            String st = o.getStatus();
            if (!"DELIVERED".equals(st) && !"PARTIALLY_RETURNED".equals(st)) {
                continue;
            }
            if ("FAILED".equalsIgnoreCase(o.getPaymentStatus())) {
                continue;
            }
            BigDecimal orderVal = o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO;
            BigDecimal returnedOrRefunded = BigDecimal.ZERO;
            if (o.getItems() != null) {
                for (OrderItem item : o.getItems()) {
                    List<ReturnRefund> returns = returnRepo.findByOrderItemId(item.getId());
                    if (!returns.isEmpty()) {
                        ReturnRefund latest = returns.get(returns.size() - 1);
                        String rs = latest.getStatus();
                        if ("APPROVED".equals(rs)
                                || "APPROVED_REFUNDED_TO_SOURCE".equals(rs)
                                || "APPROVED_REFUNDED_TO_STORE_CREDIT".equals(rs)
                                || "REFUNDED".equals(rs)) {
                            if (latest.getRefundAmount() != null) {
                                returnedOrRefunded = returnedOrRefunded.add(latest.getRefundAmount());
                            }
                        }
                    }
                }
            }
            BigDecimal netRetained = orderVal.subtract(returnedOrRefunded).max(BigDecimal.ZERO);
            totalLtv = totalLtv.add(netRetained);
        }
        return totalLtv.max(BigDecimal.ZERO);
    }

    private void voidLoyaltyPointsForReturn(Order order, OrderItem item, ReturnRefund rr) {
        if (order.getUserId() == null || rr.getRefundAmount() == null) return;
        if (!order.isLoyaltyPointsCredited()) {
            // Points were still pending — reduce or void pending points without touching available balance
            if ("REFUNDED".equals(order.getStatus()) || "RETURNED".equals(order.getStatus())) {
                order.setLoyaltyPointsEarned(0);
            } else {
                BigDecimal alreadyRefunded = calculateOrderRefundedAmount(order, null);
                BigDecimal netRemaining = (order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO)
                        .subtract(alreadyRefunded)
                        .max(BigDecimal.ZERO);
                order.setLoyaltyPointsEarned(netRemaining.divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN).intValue());
            }
            orderRepo.save(order);
            return;
        }
        int voided = rr.getRefundAmount().divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN).intValue();
        if (voided <= 0) return;
        loyaltyRepo.findByUserId(order.getUserId()).ifPresent(la -> {
            int deduct = Math.min(voided, Math.max(0, la.getPointsBalance()));
            if (deduct > 0) {
                la.setPointsBalance(la.getPointsBalance() - deduct);
                loyaltyRepo.save(la);
                LoyaltyTransaction tx = new LoyaltyTransaction();
                tx.setLoyaltyAccountId(la.getId());
                tx.setPointsDelta(-deduct);
                String itemLabel = item != null ? item.getProductName() : "returned item";
                tx.setDescription("Reversed " + deduct + " pts for returned item (" + itemLabel + ") on order " + order.getOrderNumber());
                loyaltyTxRepo.save(tx);
            }
        });
    }

    private void recordPendingLoyaltyPoints(Order order) {
        if (order.getUserId() == null || order.isLoyaltyPointsCredited()) return;
        int earned = order.getTotalAmount() != null
                ? order.getTotalAmount().divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN).intValue()
                : 0;
        order.setLoyaltyPointsEarned(earned);
        order.setLoyaltyPointsCredited(false);
        orderRepo.save(order);
    }

    private void sendOrderConfirmation(Order order) {
        String msg = "Thank you for shopping with Ahaan Collection! Order " + order.getOrderNumber()
                + " for Rs. " + order.getTotalAmount() + " is confirmed. Est. delivery: " + order.getEstimatedDeliveryDate();
        notificationService.sendEmail(order.getUserId(), order.getGuestEmail(), "ORDER_CONFIRMED",
                "Order Confirmed: " + order.getOrderNumber(), msg);
        notificationService.sendSms(order.getUserId(), order.getGuestPhone(), "ORDER_CONFIRMED", msg);
        notificationService.sendWhatsApp(order.getUserId(), order.getGuestPhone(), "ORDER_CONFIRMED", msg);
    }
}
