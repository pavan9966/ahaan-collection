package com.ahaancollection.service;

import com.ahaancollection.config.AppProperties;
import com.ahaancollection.entity.AuditLog;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.repository.AuditLogRepository;
import com.ahaancollection.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository auditRepo;
    private final AppProperties props;

    public AuditService(AuditLogRepository auditRepo, AppProperties props) {
        this.auditRepo = auditRepo;
        this.props = props;
    }

    public void log(String action, String entityType, String entityId, String details) {
        AuditLog entry = new AuditLog();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            entry.setAdminId(principal.getId());
            entry.setAdminEmail(principal.getEmail());
        }
        entry.setAction(action);
        entry.setEntityType(entityType);
        entry.setEntityId(entityId);
        entry.setDetails(details);
        auditRepo.save(entry);
    }

    public void verifyCaptchaIfEnabled(String captchaToken) {
        if (!props.getSecurity().isCaptchaEnabled()) {
            return;
        }
        if (captchaToken == null || captchaToken.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CAPTCHA verification is required.");
        }
        // Hook for Google reCAPTCHA / Cloudflare Turnstile siteverify API call
        if ("INVALID_CAPTCHA".equals(captchaToken)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CAPTCHA verification failed.");
        }
    }
}
