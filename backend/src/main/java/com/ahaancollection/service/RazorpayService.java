package com.ahaancollection.service;

import com.razorpay.RazorpayClient;
import com.ahaancollection.config.RazorpayProperties;
import com.ahaancollection.entity.Order;
import com.ahaancollection.entity.Payment;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.repository.OrderRepository;
import com.ahaancollection.repository.PaymentRepository;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class RazorpayService {

    private final RazorpayProperties props;
    private final OrderRepository orderRepo;
    private final PaymentRepository paymentRepo;
    private final OrderService orderService;
    private final AuditService auditService;

    public RazorpayService(RazorpayProperties props, OrderRepository orderRepo,
                           PaymentRepository paymentRepo, OrderService orderService,
                           AuditService auditService) {
        this.props = props;
        this.orderRepo = orderRepo;
        this.paymentRepo = paymentRepo;
        this.orderService = orderService;
        this.auditService = auditService;
    }

    @Transactional
    public Map<String, Object> createOrder(Long userId, String orderNumber) {
        if (!props.isEnabled()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Razorpay payments are currently disabled.");
        }
        Order order = orderRepo.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found."));
        if (userId != null && order.getUserId() != null && !order.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Access denied.");
        }
        if ("COD".equalsIgnoreCase(order.getPaymentMethod())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "COD orders do not require Razorpay checkout.");
        }
        if ("PAID".equalsIgnoreCase(order.getPaymentStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This order is already paid.");
        }

        long amountPaise = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).longValue();
        boolean dummy = props.isDummyMode();
        String rpOrderId;
        String dummyPaymentId = null;
        String dummySignature = null;

        if (dummy) {
            long ts = System.currentTimeMillis();
            rpOrderId = "order_dummy_" + ts;
            dummyPaymentId = "pay_dummy_" + ts;
            dummySignature = computeHmacSha256Hex(rpOrderId + "|" + dummyPaymentId, props.getKeySecret());
        } else {
            try {
                RazorpayClient client = new RazorpayClient(props.getKeyId(), props.getKeySecret());
                JSONObject req = new JSONObject();
                req.put("amount", amountPaise);
                req.put("currency", "INR");
                req.put("receipt", order.getOrderNumber());
                com.razorpay.Order rpOrder = client.orders.create(req);
                rpOrderId = rpOrder.get("id");
            } catch (Exception ex) {
                throw new ApiException(HttpStatus.BAD_GATEWAY, "Unable to create Razorpay order: " + ex.getMessage());
            }
        }

        Payment payment = paymentRepo.findByOrderId(order.getId()).stream().findFirst().orElseGet(Payment::new);
        payment.setOrderId(order.getId());
        payment.setGatewayProvider(dummy ? "RAZORPAY_DUMMY" : "RAZORPAY");
        payment.setGatewayReference(rpOrderId);
        payment.setMethod(order.getPaymentMethod());
        payment.setAmount(order.getTotalAmount());
        payment.setStatus("INITIATED");
        paymentRepo.save(payment);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("orderId", rpOrderId);
        response.put("appOrderNumber", order.getOrderNumber());
        response.put("amount", amountPaise);
        response.put("amountInr", order.getTotalAmount());
        response.put("currency", "INR");
        response.put("keyId", props.getKeyId());
        response.put("mode", dummy ? "dummy" : "live");
        if (dummy) {
            response.put("dummyPaymentId", dummyPaymentId);
            response.put("dummySignature", dummySignature);
        }
        return response;
    }

    @Transactional
    public Map<String, Object> verifyPayment(Long userId, String appOrderNumber, String razorpayOrderId,
                                             String razorpayPaymentId, String razorpaySignature,
                                             boolean simulateFailure) {
        Order order = resolveOrder(appOrderNumber, razorpayOrderId);
        if (userId != null && order.getUserId() != null && !order.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Access denied.");
        }

        boolean validSignature = !simulateFailure
                && razorpayOrderId != null && !razorpayOrderId.isBlank()
                && razorpayPaymentId != null && !razorpayPaymentId.isBlank()
                && razorpaySignature != null && !razorpaySignature.isBlank()
                && verifyHmacSha256(razorpayOrderId + "|" + razorpayPaymentId, razorpaySignature, props.getKeySecret());

        if (!validSignature) {
            String reason = simulateFailure ? "Payment failed in Razorpay checkout" : "Invalid Razorpay payment signature";
            Order failedOrder = orderService.confirmPayment(order.getOrderNumber(), razorpayOrderId, false, reason);
            auditService.log("RAZORPAY_VERIFY_FAILED", "Order", failedOrder.getOrderNumber(), reason);
            return Map.of(
                    "success", false,
                    "orderNumber", failedOrder.getOrderNumber(),
                    "status", failedOrder.getStatus(),
                    "paymentStatus", failedOrder.getPaymentStatus(),
                    "message", "Payment Failed for Order #" + failedOrder.getOrderNumber() + ". Order has been cancelled."
            );
        }

        Order confirmedOrder = orderService.confirmPayment(order.getOrderNumber(), razorpayOrderId, true, null);
        auditService.log("RAZORPAY_VERIFY_SUCCESS", "Order", confirmedOrder.getOrderNumber(), "Payment ID: " + razorpayPaymentId);
        return Map.of(
                "success", true,
                "orderNumber", confirmedOrder.getOrderNumber(),
                "status", confirmedOrder.getStatus(),
                "paymentStatus", confirmedOrder.getPaymentStatus(),
                "paymentId", razorpayPaymentId,
                "message", "Payment Successful! Order #" + confirmedOrder.getOrderNumber() + " is now confirmed."
        );
    }

    public Map<String, Object> handleWebhook(String rawBody, String signatureHeader) {
        if (!props.isDummyMode() || (signatureHeader != null && !signatureHeader.isBlank())) {
            if (signatureHeader == null || !verifyHmacSha256(rawBody, signatureHeader, props.getWebhookSecret())) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid Razorpay webhook signature.");
            }
        }
        auditService.log("RAZORPAY_WEBHOOK", "Payment", "webhook", "Received Razorpay webhook (" + (props.isDummyMode() ? "dummy" : "live") + ")");
        return Map.of("status", "ok", "mode", props.isDummyMode() ? "dummy" : "live");
    }

    private Order resolveOrder(String appOrderNumber, String razorpayOrderId) {
        if (appOrderNumber != null && !appOrderNumber.isBlank()) {
            return orderRepo.findByOrderNumber(appOrderNumber)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found."));
        }
        if (razorpayOrderId != null && !razorpayOrderId.isBlank()) {
            Payment payment = paymentRepo.findByGatewayReference(razorpayOrderId)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payment record not found for Razorpay order."));
            return orderRepo.findById(payment.getOrderId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found."));
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Order identifier is required.");
    }

    public String computeHmacSha256Hex(String data, String secret) {
        try {
            Mac sha256Hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256Hmac.init(secretKey);
            byte[] hash = sha256Hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to compute HMAC-SHA256 signature", ex);
        }
    }

    private boolean verifyHmacSha256(String data, String providedHex, String secret) {
        if (providedHex == null || secret == null) return false;
        String expected = computeHmacSha256Hex(data, secret);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                providedHex.trim().toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }
}
