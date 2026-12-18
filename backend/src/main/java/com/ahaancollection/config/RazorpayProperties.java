package com.ahaancollection.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "razorpay")
public class RazorpayProperties {
    private boolean enabled = true;
    private String mode = "dummy"; // dummy | live
    private String keyId = "rzp_test_dummy_ahaan_key";
    private String keySecret = "dummy_secret_key_for_local_testing";
    private String webhookSecret = "dummy_webhook_secret_for_local_testing";

    public boolean isDummyMode() {
        return "dummy".equalsIgnoreCase(mode)
                || keyId == null
                || keyId.isBlank()
                || keyId.startsWith("rzp_test_dummy_")
                || keySecret == null
                || keySecret.isBlank();
    }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public String getKeyId() { return keyId; }
    public void setKeyId(String keyId) { this.keyId = keyId; }
    public String getKeySecret() { return keySecret; }
    public void setKeySecret(String keySecret) { this.keySecret = keySecret; }
    public String getWebhookSecret() { return webhookSecret; }
    public void setWebhookSecret(String webhookSecret) { this.webhookSecret = webhookSecret; }
}
