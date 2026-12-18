package com.ahaancollection.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.List;

@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String frontendUrl = "http://localhost:5173";
    private List<String> corsAllowedOrigins = List.of("http://localhost:5173");
    private Jwt jwt = new Jwt();
    private Security security = new Security();
    private Store store = new Store();
    private Cod cod = new Cod();
    private Shipping shipping = new Shipping();
    private Integrations integrations = new Integrations();

    public String getFrontendUrl() { return frontendUrl; }
    public void setFrontendUrl(String frontendUrl) { this.frontendUrl = frontendUrl; }
    public List<String> getCorsAllowedOrigins() { return corsAllowedOrigins; }
    public void setCorsAllowedOrigins(List<String> corsAllowedOrigins) { this.corsAllowedOrigins = corsAllowedOrigins; }
    public Jwt getJwt() { return jwt; }
    public void setJwt(Jwt jwt) { this.jwt = jwt; }
    public Security getSecurity() { return security; }
    public void setSecurity(Security security) { this.security = security; }
    public Store getStore() { return store; }
    public void setStore(Store store) { this.store = store; }
    public Cod getCod() { return cod; }
    public void setCod(Cod cod) { this.cod = cod; }
    public Shipping getShipping() { return shipping; }
    public void setShipping(Shipping shipping) { this.shipping = shipping; }
    public Integrations getIntegrations() { return integrations; }
    public void setIntegrations(Integrations integrations) { this.integrations = integrations; }

    public static class Jwt {
        private String secret;
        private long accessTokenExpirationMs = 1800000L;
        private long refreshTokenExpirationMs = 604800000L;

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public long getAccessTokenExpirationMs() { return accessTokenExpirationMs; }
        public void setAccessTokenExpirationMs(long accessTokenExpirationMs) { this.accessTokenExpirationMs = accessTokenExpirationMs; }
        public long getRefreshTokenExpirationMs() { return refreshTokenExpirationMs; }
        public void setRefreshTokenExpirationMs(long refreshTokenExpirationMs) { this.refreshTokenExpirationMs = refreshTokenExpirationMs; }
    }

    public static class Security {
        private int maxFailedLoginAttempts = 5;
        private int lockoutDurationMinutes = 15;
        private int rateLimitRequestsPerMinute = 60;
        private boolean captchaEnabled = false;
        private String captchaSecret;
        private boolean admin2faRequired = false;

        public int getMaxFailedLoginAttempts() { return maxFailedLoginAttempts; }
        public void setMaxFailedLoginAttempts(int maxFailedLoginAttempts) { this.maxFailedLoginAttempts = maxFailedLoginAttempts; }
        public int getLockoutDurationMinutes() { return lockoutDurationMinutes; }
        public void setLockoutDurationMinutes(int lockoutDurationMinutes) { this.lockoutDurationMinutes = lockoutDurationMinutes; }
        public int getRateLimitRequestsPerMinute() { return rateLimitRequestsPerMinute; }
        public void setRateLimitRequestsPerMinute(int rateLimitRequestsPerMinute) { this.rateLimitRequestsPerMinute = rateLimitRequestsPerMinute; }
        public boolean isCaptchaEnabled() { return captchaEnabled; }
        public void setCaptchaEnabled(boolean captchaEnabled) { this.captchaEnabled = captchaEnabled; }
        public String getCaptchaSecret() { return captchaSecret; }
        public void setCaptchaSecret(String captchaSecret) { this.captchaSecret = captchaSecret; }
        public boolean isAdmin2faRequired() { return admin2faRequired; }
        public void setAdmin2faRequired(boolean admin2faRequired) { this.admin2faRequired = admin2faRequired; }
    }

    public static class Store {
        private String name = "Ahaan Collection Heritage Sarees & Dresses";
        private String gstin = "29AABCV1234F1Z5";
        private String address = "Bengaluru, Karnataka";
        private String stateCode = "29";
        private String supportEmail = "care@ahaancollection.com";
        private String supportPhone = "+91-80-4123-5678";
        private String whatsappNumber = "+919845012345";
        private int lowStockThreshold = 5;
        private int stockReservationMinutes = 15;
        private int abandonedCartHours = 24;
        private int guestSessionRetentionDays = 30;
        private int refundProcessingDays = 5;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getGstin() { return gstin; }
        public void setGstin(String gstin) { this.gstin = gstin; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getStateCode() { return stateCode; }
        public void setStateCode(String stateCode) { this.stateCode = stateCode; }
        public String getSupportEmail() { return supportEmail; }
        public void setSupportEmail(String supportEmail) { this.supportEmail = supportEmail; }
        public String getSupportPhone() { return supportPhone; }
        public void setSupportPhone(String supportPhone) { this.supportPhone = supportPhone; }
        public String getWhatsappNumber() { return whatsappNumber; }
        public void setWhatsappNumber(String whatsappNumber) { this.whatsappNumber = whatsappNumber; }
        public int getLowStockThreshold() { return lowStockThreshold; }
        public void setLowStockThreshold(int lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
        public int getStockReservationMinutes() { return stockReservationMinutes; }
        public void setStockReservationMinutes(int stockReservationMinutes) { this.stockReservationMinutes = stockReservationMinutes; }
        public int getAbandonedCartHours() { return abandonedCartHours; }
        public void setAbandonedCartHours(int abandonedCartHours) { this.abandonedCartHours = abandonedCartHours; }
        public int getGuestSessionRetentionDays() { return guestSessionRetentionDays; }
        public void setGuestSessionRetentionDays(int guestSessionRetentionDays) { this.guestSessionRetentionDays = guestSessionRetentionDays; }
        public int getRefundProcessingDays() { return refundProcessingDays; }
        public void setRefundProcessingDays(int refundProcessingDays) { this.refundProcessingDays = refundProcessingDays; }
    }

    public static class Cod {
        private boolean enabled = true;
        private BigDecimal maxOrderValue = new BigDecimal("15000");
        private BigDecimal fee = new BigDecimal("49");

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public BigDecimal getMaxOrderValue() { return maxOrderValue; }
        public void setMaxOrderValue(BigDecimal maxOrderValue) { this.maxOrderValue = maxOrderValue; }
        public BigDecimal getFee() { return fee; }
        public void setFee(BigDecimal fee) { this.fee = fee; }
    }

    public static class Shipping {
        private BigDecimal freeShippingThreshold = new BigDecimal("1999");
        private BigDecimal defaultFee = new BigDecimal("99");

        public BigDecimal getFreeShippingThreshold() { return freeShippingThreshold; }
        public void setFreeShippingThreshold(BigDecimal freeShippingThreshold) { this.freeShippingThreshold = freeShippingThreshold; }
        public BigDecimal getDefaultFee() { return defaultFee; }
        public void setDefaultFee(BigDecimal defaultFee) { this.defaultFee = defaultFee; }
    }

    public static class Integrations {
        private Gateway paymentGateway = new Gateway();
        private Courier courier = new Courier();
        private SmsWhatsapp smsWhatsapp = new SmsWhatsapp();
        private Storage storage = new Storage();
        private Social social = new Social();

        public Gateway getPaymentGateway() { return paymentGateway; }
        public void setPaymentGateway(Gateway paymentGateway) { this.paymentGateway = paymentGateway; }
        public Courier getCourier() { return courier; }
        public void setCourier(Courier courier) { this.courier = courier; }
        public SmsWhatsapp getSmsWhatsapp() { return smsWhatsapp; }
        public void setSmsWhatsapp(SmsWhatsapp smsWhatsapp) { this.smsWhatsapp = smsWhatsapp; }
        public Storage getStorage() { return storage; }
        public void setStorage(Storage storage) { this.storage = storage; }
        public Social getSocial() { return social; }
        public void setSocial(Social social) { this.social = social; }

        public static class Gateway {
            private String provider = "sandbox";
            private String keyId;
            private String keySecret;
            private String webhookSecret;
            public String getProvider() { return provider; }
            public void setProvider(String provider) { this.provider = provider; }
            public String getKeyId() { return keyId; }
            public void setKeyId(String keyId) { this.keyId = keyId; }
            public String getKeySecret() { return keySecret; }
            public void setKeySecret(String keySecret) { this.keySecret = keySecret; }
            public String getWebhookSecret() { return webhookSecret; }
            public void setWebhookSecret(String webhookSecret) { this.webhookSecret = webhookSecret; }
        }

        public static class Courier {
            private String provider = "sandbox";
            private String apiToken;
            public String getProvider() { return provider; }
            public void setProvider(String provider) { this.provider = provider; }
            public String getApiToken() { return apiToken; }
            public void setApiToken(String apiToken) { this.apiToken = apiToken; }
        }

        public static class SmsWhatsapp {
            private String provider = "sandbox";
            private String apiKey;
            private String senderId = "AHAAN";
            public String getProvider() { return provider; }
            public void setProvider(String provider) { this.provider = provider; }
            public String getApiKey() { return apiKey; }
            public void setApiKey(String apiKey) { this.apiKey = apiKey; }
            public String getSenderId() { return senderId; }
            public void setSenderId(String senderId) { this.senderId = senderId; }
        }

        public static class Storage {
            private String provider = "local";
            private String uploadDir = "./uploads";
            private String cdnBaseUrl = "/uploads";
            public String getProvider() { return provider; }
            public void setProvider(String provider) { this.provider = provider; }
            public String getUploadDir() { return uploadDir; }
            public void setUploadDir(String uploadDir) { this.uploadDir = uploadDir; }
            public String getCdnBaseUrl() { return cdnBaseUrl; }
            public void setCdnBaseUrl(String cdnBaseUrl) { this.cdnBaseUrl = cdnBaseUrl; }
        }

        public static class Social {
            private String googleClientId;
            private String googleClientSecret;
            private String googleRedirectUri = "http://localhost:8080/api/auth/oauth2/callback/google";
            private String facebookAppId;
            private String facebookAppSecret;
            private String facebookRedirectUri = "http://localhost:8080/api/auth/oauth2/callback/facebook";

            public String getGoogleClientId() { return googleClientId; }
            public void setGoogleClientId(String googleClientId) { this.googleClientId = googleClientId; }
            public String getGoogleClientSecret() { return googleClientSecret; }
            public void setGoogleClientSecret(String googleClientSecret) { this.googleClientSecret = googleClientSecret; }
            public String getGoogleRedirectUri() { return googleRedirectUri; }
            public void setGoogleRedirectUri(String googleRedirectUri) { this.googleRedirectUri = googleRedirectUri; }
            public String getFacebookAppId() { return facebookAppId; }
            public void setFacebookAppId(String facebookAppId) { this.facebookAppId = facebookAppId; }
            public String getFacebookAppSecret() { return facebookAppSecret; }
            public void setFacebookAppSecret(String facebookAppSecret) { this.facebookAppSecret = facebookAppSecret; }
            public String getFacebookRedirectUri() { return facebookRedirectUri; }
            public void setFacebookRedirectUri(String facebookRedirectUri) { this.facebookRedirectUri = facebookRedirectUri; }
        }
    }
}
