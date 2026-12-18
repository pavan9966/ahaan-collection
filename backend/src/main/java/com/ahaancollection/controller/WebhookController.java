package com.ahaancollection.controller;

import com.ahaancollection.exception.ApiException;
import com.ahaancollection.integration.PaymentGateway;
import com.ahaancollection.repository.ShipmentRepository;
import com.ahaancollection.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    private final PaymentGateway paymentGateway;
    private final OrderService orderService;
    private final ShipmentRepository shipmentRepo;

    public WebhookController(PaymentGateway paymentGateway, OrderService orderService, ShipmentRepository shipmentRepo) {
        this.paymentGateway = paymentGateway;
        this.orderService = orderService;
        this.shipmentRepo = shipmentRepo;
    }

    @PostMapping("/payment")
    public ResponseEntity<?> handlePaymentWebhook(
            @RequestHeader(value = "X-Gateway-Signature", required = false) String signature,
            @RequestBody Map<String, Object> payload
    ) {
        if (!paymentGateway.verifyWebhookSignature(payload.toString(), signature)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid webhook signature.");
        }
        String orderNumber = (String) payload.get("orderNumber");
        String ref = (String) payload.get("gatewayReference");
        boolean success = Boolean.parseBoolean(payload.getOrDefault("success", true).toString());
        String reason = (String) payload.get("failureReason");
        orderService.confirmPayment(orderNumber, ref, success, reason);
        return ResponseEntity.ok(Map.of("received", true));
    }

    @PostMapping("/courier")
    public ResponseEntity<?> handleCourierWebhook(@RequestBody Map<String, String> payload) {
        String tracking = payload.get("trackingNumber");
        String status = payload.get("status");
        shipmentRepo.findByTrackingNumber(tracking).ifPresent(s -> {
            s.setStatus(status);
            shipmentRepo.save(s);
        });
        return ResponseEntity.ok(Map.of("received", true));
    }
}
