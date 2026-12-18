package com.ahaancollection.integration;

import java.math.BigDecimal;
import java.util.Map;

public interface PaymentGateway {
    PaymentInitResponse initiatePayment(String orderNumber, BigDecimal amount, String method, String customerEmail);
    boolean verifyWebhookSignature(String payload, String signature);
    RefundResponse issueRefund(String gatewayReference, BigDecimal amount);

    record PaymentInitResponse(String gatewayProvider, String gatewayReference, String redirectUrl, Map<String, Object> hostedParams) {}
    record RefundResponse(boolean success, String refundReference, String message) {}
}
