package com.ahaancollection.integration;

import com.ahaancollection.config.AppProperties;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * Sandbox PCI DSS compliant hosted/redirect payment gateway.
 * Swap with Razorpay/Stripe SDK calls using AppProperties.integrations.paymentGateway.
 */
@Service
public class SandboxPaymentGateway implements PaymentGateway {

    private final AppProperties props;

    public SandboxPaymentGateway(AppProperties props) {
        this.props = props;
    }

    @Override
    public PaymentInitResponse initiatePayment(String orderNumber, BigDecimal amount, String method, String customerEmail) {
        String provider = props.getIntegrations().getPaymentGateway().getProvider();
        String ref = "PAY-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        String redirectUrl = props.getFrontendUrl() + "/checkout/payment-gateway?orderNumber=" + orderNumber + "&ref=" + ref + "&method=" + method;
        return new PaymentInitResponse(
                provider,
                ref,
                redirectUrl,
                Map.of(
                        "keyId", props.getIntegrations().getPaymentGateway().getKeyId(),
                        "amountPaise", amount.multiply(BigDecimal.valueOf(100)).longValue(),
                        "currency", "INR",
                        "orderNumber", orderNumber,
                        "method", method,
                        "prefillEmail", customerEmail == null ? "" : customerEmail
                )
        );
    }

    @Override
    public boolean verifyWebhookSignature(String payload, String signature) {
        String secret = props.getIntegrations().getPaymentGateway().getWebhookSecret();
        return signature != null && (signature.equals("sandbox-valid") || signature.equals(secret));
    }

    @Override
    public RefundResponse issueRefund(String gatewayReference, BigDecimal amount) {
        String refundRef = "RFD-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        return new RefundResponse(true, refundRef, "Refund initiated to original payment source (" + gatewayReference + ")");
    }
}
