package com.ahaancollection.service;

import com.ahaancollection.config.AppProperties;
import com.ahaancollection.exception.ApiException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

@Service
public class SocialOAuthService {

    public record SocialProfile(String provider, String providerId, String email, String name) {}

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE = new ParameterizedTypeReference<>() {};

    private final AppProperties props;
    private final RestClient restClient;

    public SocialOAuthService(AppProperties props) {
        this.props = props;
        this.restClient = RestClient.create();
    }

    public String buildAuthorizationUrl(String provider, String redirectPath) {
        String p = normalizeProvider(provider);
        String state = encodeState(sanitizeRedirect(redirectPath));
        AppProperties.Integrations.Social social = props.getIntegrations().getSocial();

        if ("GOOGLE".equals(p)) {
            if (!isConfigured(social.getGoogleClientId()) || !isConfigured(social.getGoogleClientSecret())) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Google login is not configured yet. Please set GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET.");
            }
            return "https://accounts.google.com/o/oauth2/v2/auth"
                    + "?client_id=" + urlEncode(social.getGoogleClientId())
                    + "&redirect_uri=" + urlEncode(social.getGoogleRedirectUri())
                    + "&response_type=code"
                    + "&scope=" + urlEncode("openid email profile")
                    + "&access_type=offline"
                    + "&prompt=select_account"
                    + "&state=" + urlEncode(state);
        }

        if (!isConfigured(social.getFacebookAppId()) || !isConfigured(social.getFacebookAppSecret())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Facebook login is not configured yet. Please set FACEBOOK_APP_ID and FACEBOOK_APP_SECRET.");
        }
        return "https://www.facebook.com/v19.0/dialog/oauth"
                + "?client_id=" + urlEncode(social.getFacebookAppId())
                + "&redirect_uri=" + urlEncode(social.getFacebookRedirectUri())
                + "&response_type=code"
                + "&scope=" + urlEncode("email,public_profile")
                + "&state=" + urlEncode(state);
    }

    public SocialProfile exchangeCodeForProfile(String provider, String code) {
        String p = normalizeProvider(provider);
        if (code == null || code.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Authorization code missing from " + p + " callback.");
        }
        AppProperties.Integrations.Social social = props.getIntegrations().getSocial();

        if ("GOOGLE".equals(p)) {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("code", code);
            form.add("client_id", social.getGoogleClientId());
            form.add("client_secret", social.getGoogleClientSecret());
            form.add("redirect_uri", social.getGoogleRedirectUri());
            form.add("grant_type", "authorization_code");

            Map<String, Object> tokenRes = restClient.post()
                    .uri("https://oauth2.googleapis.com/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(MAP_TYPE);

            String accessToken = tokenRes != null ? (String) tokenRes.get("access_token") : null;
            if (accessToken == null || accessToken.isBlank()) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "Failed to obtain Google access token.");
            }

            Map<String, Object> profile = restClient.get()
                    .uri("https://www.googleapis.com/oauth2/v3/userinfo")
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .body(MAP_TYPE);

            if (profile == null || profile.get("email") == null) {
                throw new ApiException(HttpStatus.UNAUTHORIZED, "Google did not return an email address.");
            }
            return new SocialProfile(
                    "GOOGLE",
                    String.valueOf(profile.get("sub")),
                    String.valueOf(profile.get("email")),
                    profile.get("name") != null ? String.valueOf(profile.get("name")) : null
            );
        }

        String tokenUrl = "https://graph.facebook.com/v19.0/oauth/access_token"
                + "?client_id=" + urlEncode(social.getFacebookAppId())
                + "&redirect_uri=" + urlEncode(social.getFacebookRedirectUri())
                + "&client_secret=" + urlEncode(social.getFacebookAppSecret())
                + "&code=" + urlEncode(code);

        Map<String, Object> tokenRes = restClient.get()
                .uri(tokenUrl)
                .retrieve()
                .body(MAP_TYPE);

        String accessToken = tokenRes != null ? (String) tokenRes.get("access_token") : null;
        if (accessToken == null || accessToken.isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Failed to obtain Facebook access token.");
        }

        String userUrl = "https://graph.facebook.com/me?fields=id,name,email&access_token=" + urlEncode(accessToken);
        Map<String, Object> profile = restClient.get()
                .uri(userUrl)
                .retrieve()
                .body(MAP_TYPE);

        if (profile == null || profile.get("email") == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED,
                    "Facebook did not return an email address. Please ensure email permission is granted.");
        }
        return new SocialProfile(
                "FACEBOOK",
                String.valueOf(profile.get("id")),
                String.valueOf(profile.get("email")),
                profile.get("name") != null ? String.valueOf(profile.get("name")) : null
        );
    }

    public String decodeStateRedirect(String state) {
        if (state == null || state.isBlank()) return "/";
        try {
            String decoded = new String(Base64.getUrlDecoder().decode(state), StandardCharsets.UTF_8);
            return sanitizeRedirect(decoded);
        } catch (IllegalArgumentException ex) {
            return "/";
        }
    }

    private String normalizeProvider(String provider) {
        if (provider == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Provider is required.");
        String p = provider.trim().toUpperCase();
        if (!"GOOGLE".equals(p) && !"FACEBOOK".equals(p)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported social provider: " + provider);
        }
        return p;
    }

    public boolean isGoogleConfigured() {
        AppProperties.Integrations.Social social = props.getIntegrations().getSocial();
        return isConfigured(social.getGoogleClientId()) && isConfigured(social.getGoogleClientSecret());
    }

    public boolean isFacebookConfigured() {
        AppProperties.Integrations.Social social = props.getIntegrations().getSocial();
        return isConfigured(social.getFacebookAppId()) && isConfigured(social.getFacebookAppSecret());
    }

    private boolean isConfigured(String val) {
        return val != null && !val.isBlank() && !val.startsWith("sandbox-");
    }

    private String encodeState(String redirectPath) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(redirectPath.getBytes(StandardCharsets.UTF_8));
    }

    private String sanitizeRedirect(String path) {
        if (path == null || path.isBlank() || !path.startsWith("/") || path.startsWith("//")) {
            return "/";
        }
        return path;
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}
