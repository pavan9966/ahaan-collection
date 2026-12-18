package com.ahaancollection.controller;

import com.ahaancollection.config.AppProperties;
import com.ahaancollection.service.AuthService;
import com.ahaancollection.service.SocialOAuthService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SocialOAuthService socialOAuthService;
    private final AppProperties props;

    public AuthController(AuthService authService, SocialOAuthService socialOAuthService, AppProperties props) {
        this.authService = authService;
        this.socialOAuthService = socialOAuthService;
        this.props = props;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(authService.registerWithEmail(
                req.get("name"), req.get("email"), req.get("phone"),
                req.get("password"), req.get("referralCode"), req.get("captchaToken")));
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(authService.verifyAccount(req.get("identifier"), req.get("code")));
    }

    @PostMapping("/otp/send")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(authService.sendMobileOtp(
                req.get("phone"), req.getOrDefault("purpose", "LOGIN"), req.get("captchaToken")));
    }

    @PostMapping("/otp/login")
    public ResponseEntity<?> loginOtp(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(authService.loginWithOtp(
                req.get("phone"), req.get("name"), req.get("code"), req.get("referralCode")));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(authService.loginWithPassword(
                req.get("identifier"), req.get("password"), req.get("twoFactorCode"), req.get("captchaToken")));
    }

    @PostMapping("/social")
    public ResponseEntity<?> social(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(authService.socialLogin(
                req.get("provider"), req.get("providerId"), req.get("email"), req.get("name")));
    }

    @PostMapping("/password-reset/request")
    public ResponseEntity<?> requestReset(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(authService.requestPasswordReset(req.get("identifier")));
    }

    @PostMapping("/password-reset/confirm")
    public ResponseEntity<?> confirmReset(@RequestBody Map<String, String> req) {
        authService.resetPassword(req.get("identifier"), req.get("code"), req.get("newPassword"));
        return ResponseEntity.ok(Map.of("message", "Password updated successfully."));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(authService.refreshToken(req.get("refreshToken")));
    }

    @GetMapping("/oauth2/providers")
    public ResponseEntity<?> oauthProviders() {
        return ResponseEntity.ok(Map.of(
                "googleConfigured", socialOAuthService.isGoogleConfigured(),
                "facebookConfigured", socialOAuthService.isFacebookConfigured()
        ));
    }

    @GetMapping("/oauth2/authorize/{provider}")
    public ResponseEntity<Void> oauthAuthorize(
            @PathVariable String provider,
            @RequestParam(required = false, defaultValue = "/") String redirect
    ) {
        try {
            String authUrl = socialOAuthService.buildAuthorizationUrl(provider, redirect);
            return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(authUrl)).build();
        } catch (Exception ex) {
            String errorUrl = props.getFrontendUrl() + "/login?oauthError="
                    + URLEncoder.encode(ex.getMessage() != null ? ex.getMessage() : "Unable to start social login.", StandardCharsets.UTF_8);
            return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(errorUrl)).build();
        }
    }

    @GetMapping("/oauth2/callback/{provider}")
    public ResponseEntity<Void> oauthCallback(
            @PathVariable String provider,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String error,
            @RequestParam(name = "error_description", required = false) String errorDescription
    ) {
        String frontendBase = props.getFrontendUrl();
        if (error != null && !error.isBlank()) {
            String msg = (errorDescription != null && !errorDescription.isBlank())
                    ? errorDescription : "Social login was cancelled or denied.";
            String errUrl = frontendBase + "/login?oauthError=" + URLEncoder.encode(msg, StandardCharsets.UTF_8);
            return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(errUrl)).build();
        }
        try {
            SocialOAuthService.SocialProfile profile = socialOAuthService.exchangeCodeForProfile(provider, code);
            Map<String, Object> authRes = authService.socialLogin(
                    profile.provider(), profile.providerId(), profile.email(), profile.name());
            String redirectPath = socialOAuthService.decodeStateRedirect(state);
            String fragment = "accessToken=" + URLEncoder.encode((String) authRes.get("accessToken"), StandardCharsets.UTF_8)
                    + "&refreshToken=" + URLEncoder.encode((String) authRes.get("refreshToken"), StandardCharsets.UTF_8)
                    + "&redirect=" + URLEncoder.encode(redirectPath, StandardCharsets.UTF_8);
            URI target = URI.create(frontendBase + "/oauth2/callback#" + fragment);
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.CACHE_CONTROL, "no-store")
                    .location(target)
                    .build();
        } catch (Exception ex) {
            String errUrl = frontendBase + "/login?oauthError="
                    + URLEncoder.encode(ex.getMessage() != null ? ex.getMessage() : "Social authentication failed.", StandardCharsets.UTF_8);
            return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(errUrl)).build();
        }
    }
}
