package com.ahaancollection.service;

import com.ahaancollection.config.AppProperties;
import com.ahaancollection.entity.*;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.integration.NotificationService;
import com.ahaancollection.repository.*;
import com.ahaancollection.security.JwtService;
import com.ahaancollection.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final OtpTokenRepository otpRepo;
    private final LoyaltyAccountRepository loyaltyRepo;
    private final ReferralRepository referralRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final AppProperties props;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UserRepository userRepo, OtpTokenRepository otpRepo, LoyaltyAccountRepository loyaltyRepo,
                       ReferralRepository referralRepo, PasswordEncoder passwordEncoder, JwtService jwtService,
                       NotificationService notificationService, AuditService auditService, AppProperties props) {
        this.userRepo = userRepo;
        this.otpRepo = otpRepo;
        this.loyaltyRepo = loyaltyRepo;
        this.referralRepo = referralRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.notificationService = notificationService;
        this.auditService = auditService;
        this.props = props;
    }

    private String normalizePhone(String raw) {
        if (raw == null) return "";
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() == 12 && digits.startsWith("91")) {
            digits = digits.substring(2);
        } else if (digits.length() == 11 && digits.startsWith("0")) {
            digits = digits.substring(1);
        }
        return digits;
    }

    @Transactional
    public Map<String, Object> registerWithEmail(String name, String email, String phone, String password, String referralCode, String captchaToken) {
        auditService.verifyCaptchaIfEnabled(captchaToken);
        String cleanEmail = (email != null && !email.isBlank()) ? email.trim().toLowerCase() : null;
        String cleanPhone = (phone != null && !phone.isBlank()) ? normalizePhone(phone) : null;

        if (cleanEmail == null && cleanPhone == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please enter either an email address or a 10-digit mobile number.");
        }
        if (cleanEmail != null) {
            if (password == null || password.trim().length() < 6) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Password must be at least 6 characters when registering with an email address.");
            }
            if (userRepo.existsByEmail(cleanEmail)) {
                throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists.");
            }
        }
        if (cleanPhone != null) {
            if (!cleanPhone.matches("^[0-9]{10}$")) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Mobile number must be exactly 10 digits.");
            }
            if (userRepo.existsByPhone(cleanPhone)) {
                throw new ApiException(HttpStatus.CONFLICT, "An account with this phone number already exists.");
            }
        }

        String rawPassword = (password != null && !password.isBlank())
                ? password
                : UUID.randomUUID().toString();

        User user = new User();
        user.setName(name != null ? name.trim() : "");
        user.setEmail(cleanEmail);
        user.setPhone(cleanPhone);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(Role.CUSTOMER);
        user.setStatus("PENDING_VERIFICATION");
        user = userRepo.save(user);

        createLoyaltyAndHandleReferral(user, referralCode);

        String targetIdentifier = cleanEmail != null ? cleanEmail : cleanPhone;
        String otp = generateAndSaveOtp(targetIdentifier, "VERIFY");
        if (cleanEmail != null) {
            notificationService.sendEmail(user.getId(), cleanEmail, "REGISTRATION_VERIFY",
                    "Verify your Ahaan Collection account", "Welcome to Ahaan Collection! Your verification OTP is: " + otp);
        } else {
            notificationService.sendSms(user.getId(), cleanPhone, "REGISTRATION_VERIFY",
                    "Welcome to Ahaan Collection! Your verification OTP is: " + otp);
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("message", cleanEmail != null
                ? "Registration successful. Please verify your email with the OTP sent."
                : "Registration successful. Please verify your mobile number with the OTP sent.");
        resp.put("userId", user.getId());
        resp.put("email", cleanEmail != null ? cleanEmail : cleanPhone);
        resp.put("sandboxOtp", otp);
        return resp;
    }

    @Transactional
    public Map<String, Object> sendMobileOtp(String phone, String purpose, String captchaToken) {
        auditService.verifyCaptchaIfEnabled(captchaToken);
        String normalized = normalizePhone(phone);
        if (!normalized.matches("^[0-9]{10}$")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mobile number must be exactly 10 digits.");
        }
        User user = userRepo.findByPhone(normalized)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No account found with this mobile number. Please register first."));
        if ("BLOCKED".equals(user.getStatus()) || "DELETED".equals(user.getStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This account is inactive or blocked.");
        }
        String otp = generateAndSaveOtp(normalized, purpose);
        notificationService.sendSms(user.getId(), normalized, "OTP_" + purpose,
                "Your Ahaan Collection OTP is " + otp + ". Valid for 10 minutes.");
        return Map.of("message", "OTP sent to " + normalized, "sandboxOtp", otp);
    }

    @Transactional
    public Map<String, Object> loginWithOtp(String phone, String name, String code, String referralCode) {
        String normalized = normalizePhone(phone);
        if (!normalized.matches("^[0-9]{10}$")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mobile number must be exactly 10 digits.");
        }
        User user = userRepo.findByPhone(normalized)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No account found with this mobile number. Please register first."));

        if ("BLOCKED".equals(user.getStatus()) || "DELETED".equals(user.getStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This account is inactive or blocked.");
        }

        verifyOtpInternal(normalized, "LOGIN", code);

        user.setPhoneVerified(true);
        if ("PENDING_VERIFICATION".equals(user.getStatus())) {
            user.setStatus("ACTIVE");
        }
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(LocalDateTime.now());
        userRepo.save(user);

        return buildAuthResponse(user);
    }

    @Transactional
    public Map<String, Object> verifyAccount(String identifier, String code) {
        String id = identifier.trim().toLowerCase();
        verifyOtpInternal(id, "VERIFY", code);
        User user = userRepo.findByEmail(id).or(() -> userRepo.findByPhone(identifier.trim()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found."));
        if (user.getEmail() != null && user.getEmail().equalsIgnoreCase(id)) {
            user.setEmailVerified(true);
        } else {
            user.setPhoneVerified(true);
        }
        user.setStatus("ACTIVE");
        userRepo.save(user);
        return buildAuthResponse(user);
    }

    @Transactional
    public Map<String, Object> loginWithPassword(String identifier, String password, String twoFactorCode, String captchaToken) {
        auditService.verifyCaptchaIfEnabled(captchaToken);
        String id = identifier.trim();
        User user = userRepo.findByEmail(id.toLowerCase())
                .or(() -> userRepo.findByPhone(id))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials."));

        if ("BLOCKED".equals(user.getStatus()) || "DELETED".equals(user.getStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Account is blocked or deleted.");
        }
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.LOCKED, "Account temporarily locked due to failed attempts. Try again later.");
        }

        if (user.getPasswordHash() == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);
            if (attempts >= props.getSecurity().getMaxFailedLoginAttempts()) {
                user.setLockedUntil(LocalDateTime.now().plusMinutes(props.getSecurity().getLockoutDurationMinutes()));
            }
            userRepo.save(user);
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email/phone or password.");
        }

        if ("PENDING_VERIFICATION".equals(user.getStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Please verify your email or mobile number before logging in.");
        }

        boolean requires2fa = user.isTwoFactorEnabled() || (user.getRole() != Role.CUSTOMER && props.getSecurity().isAdmin2faRequired());
        if (requires2fa) {
            if (twoFactorCode == null || twoFactorCode.isBlank()) {
                String otp = generateAndSaveOtp(user.getEmail() != null ? user.getEmail() : user.getPhone(), "ADMIN_2FA");
                notificationService.sendEmail(user.getId(), user.getEmail(), "ADMIN_2FA", "Admin 2FA Code", "Your 2FA code: " + otp);
                return Map.of("requires2fa", true, "message", "2FA verification code sent.", "sandboxOtp", otp);
            }
            verifyOtpInternal(user.getEmail() != null ? user.getEmail() : user.getPhone(), "ADMIN_2FA", twoFactorCode);
        }

        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(LocalDateTime.now());
        userRepo.save(user);
        return buildAuthResponse(user);
    }

    @Transactional
    public Map<String, Object> socialLogin(String provider, String providerId, String email, String name) {
        String normalizedProvider = provider == null ? "GOOGLE" : provider.trim().toUpperCase();
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();
        if (normalizedEmail.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Social provider did not return an email address.");
        }

        User user = (providerId != null && !providerId.isBlank()
                ? userRepo.findBySocialProviderAndSocialProviderId(normalizedProvider, providerId)
                : java.util.Optional.<User>empty())
                .or(() -> userRepo.findByEmail(normalizedEmail))
                .orElseGet(() -> {
                    User u = new User();
                    u.setName(name != null && !name.isBlank() ? name.trim() : "Ahaan Collection Member");
                    u.setEmail(normalizedEmail);
                    u.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
                    u.setRole(Role.CUSTOMER);
                    u.setStatus("ACTIVE");
                    u.setEmailVerified(true);
                    u.setSocialProvider(normalizedProvider);
                    u.setSocialProviderId(providerId);
                    User saved = userRepo.save(u);
                    createLoyaltyAndHandleReferral(saved, null);
                    return saved;
                });

        if ("BLOCKED".equals(user.getStatus()) || "DELETED".equals(user.getStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This account is blocked or deactivated. Please contact support.");
        }
        if (user.getSocialProvider() == null) {
            user.setSocialProvider(normalizedProvider);
        }
        if (user.getSocialProviderId() == null && providerId != null && !providerId.isBlank()) {
            user.setSocialProviderId(providerId);
        }
        if (!user.isEmailVerified()) {
            user.setEmailVerified(true);
        }
        if ("PENDING_VERIFICATION".equals(user.getStatus())) {
            user.setStatus("ACTIVE");
        }
        user.setLastLoginAt(LocalDateTime.now());
        userRepo.save(user);
        return buildAuthResponse(user);
    }

    @Transactional
    public Map<String, Object> requestPasswordReset(String identifier) {
        User user = userRepo.findByEmail(identifier.trim().toLowerCase())
                .or(() -> userRepo.findByPhone(identifier.trim()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No account found for " + identifier));
        String otp = generateAndSaveOtp(identifier.trim().toLowerCase(), "RESET_PASSWORD");
        if (user.getEmail() != null) {
            notificationService.sendEmail(user.getId(), user.getEmail(), "PASSWORD_RESET",
                    "Reset your Ahaan Collection password", "Use OTP " + otp + " or link to reset your password.");
        } else {
            notificationService.sendSms(user.getId(), user.getPhone(), "PASSWORD_RESET", "Reset OTP: " + otp);
        }
        return Map.of("message", "Password reset instructions sent.", "sandboxOtp", otp);
    }

    @Transactional
    public void resetPassword(String identifier, String code, String newPassword) {
        String key = identifier.trim().toLowerCase();
        verifyOtpInternal(key, "RESET_PASSWORD", code);
        User user = userRepo.findByEmail(key).or(() -> userRepo.findByPhone(identifier.trim()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found."));
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        userRepo.save(user);
    }

    public Map<String, Object> refreshToken(String refreshToken) {
        if (!jwtService.isTokenValid(refreshToken)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token.");
        }
        Long userId = jwtService.extractUserId(refreshToken);
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found."));
        return buildAuthResponse(user);
    }

    private String generateAndSaveOtp(String identifier, String purpose) {
        String code = String.format("%06d", random.nextInt(1_000_000));
        OtpToken token = new OtpToken();
        token.setIdentifier(identifier);
        token.setPurpose(purpose);
        token.setCode(code);
        token.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        otpRepo.save(token);
        return code;
    }

    private void verifyOtpInternal(String identifier, String purpose, String code) {
        OtpToken token = otpRepo.findTopByIdentifierAndPurposeAndUsedFalseOrderByCreatedAtDesc(identifier, purpose)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "No active OTP found. Please request a new one."));
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "OTP has expired. Please request a new one.");
        }
        if (!token.getCode().equals(code)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid OTP code.");
        }
        token.setUsed(true);
        otpRepo.save(token);
    }

    private void createLoyaltyAndHandleReferral(User user, String referralCode) {
        LoyaltyAccount account = new LoyaltyAccount();
        account.setUserId(user.getId());
        account.setPointsBalance(100); // Welcome bonus
        account.setReferralCode("VAS" + user.getId() + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
        loyaltyRepo.save(account);

        if (referralCode != null && !referralCode.isBlank()) {
            loyaltyRepo.findByReferralCode(referralCode.trim().toUpperCase()).ifPresent(referrer -> {
                Referral ref = new Referral();
                ref.setReferrerUserId(referrer.getUserId());
                ref.setReferredEmail(user.getEmail() != null ? user.getEmail() : user.getPhone());
                ref.setReferralCode(referralCode.trim().toUpperCase());
                ref.setRewardCredited(true);
                referralRepo.save(ref);

                referrer.setPointsBalance(referrer.getPointsBalance() + 200);
                loyaltyRepo.save(referrer);
            });
        }
    }

    private Map<String, Object> buildAuthResponse(User user) {
        UserPrincipal principal = new UserPrincipal(user);
        String accessToken = jwtService.generateAccessToken(principal);
        String refreshToken = jwtService.generateRefreshToken(principal);
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", user.getId());
        userMap.put("name", user.getName());
        userMap.put("email", user.getEmail());
        userMap.put("phone", user.getPhone());
        userMap.put("role", user.getRole().name());
        userMap.put("marketingOptIn", user.isMarketingOptIn());
        return Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "user", userMap
        );
    }
}
