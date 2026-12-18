package com.ahaancollection.controller;

import com.ahaancollection.security.UserPrincipal;
import com.ahaancollection.service.RazorpayService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments/razorpay")
public class RazorpayController {

    private final RazorpayService razorpayService;

    public RazorpayController(RazorpayService razorpayService) {
        this.razorpayService = razorpayService;
    }

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody Map<String, String> req
    ) {
        Long userId = principal != null ? principal.getId() : null;
        return ResponseEntity.ok(razorpayService.createOrder(userId, req.get("orderNumber")));
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody Map<String, Object> req
    ) {
        Long userId = principal != null ? principal.getId() : null;
        String appOrderNumber = req.get("orderId") != null ? String.valueOf(req.get("orderId")) : null;
        String rpOrderId = req.get("razorpay_order_id") != null ? String.valueOf(req.get("razorpay_order_id")) : null;
        String rpPaymentId = req.get("razorpay_payment_id") != null ? String.valueOf(req.get("razorpay_payment_id")) : null;
        String rpSignature = req.get("razorpay_signature") != null ? String.valueOf(req.get("razorpay_signature")) : null;
        boolean simulateFailure = Boolean.TRUE.equals(req.get("simulateFailure"));
        return ResponseEntity.ok(razorpayService.verifyPayment(
                userId, appOrderNumber, rpOrderId, rpPaymentId, rpSignature, simulateFailure));
    }

    @PostMapping("/webhook")
    public ResponseEntity<?> webhook(
            @RequestBody String rawBody,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature
    ) {
        return ResponseEntity.ok(razorpayService.handleWebhook(rawBody, signature));
    }
}
