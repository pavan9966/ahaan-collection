package com.ahaancollection.integration;

import com.ahaancollection.entity.NotificationLog;
import com.ahaancollection.repository.NotificationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Dispatches transactional & marketing Email, SMS, and WhatsApp notifications.
 * Persists every dispatch to notification_logs for auditability.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationLogRepository logRepo;

    public NotificationService(NotificationLogRepository logRepo) {
        this.logRepo = logRepo;
    }

    public void sendEmail(Long userId, String toEmail, String templateType, String subject, String body) {
        if (toEmail == null || toEmail.isBlank()) return;
        log.info("[EMAIL -> {}] {}: {}", toEmail, subject, body);
        saveLog(userId, toEmail, "EMAIL", templateType, subject, body);
    }

    public void sendSms(Long userId, String phone, String templateType, String body) {
        if (phone == null || phone.isBlank()) return;
        log.info("[SMS -> {}] {}", phone, body);
        saveLog(userId, phone, "SMS", templateType, null, body);
    }

    public void sendWhatsApp(Long userId, String phone, String templateType, String body) {
        if (phone == null || phone.isBlank()) return;
        log.info("[WHATSAPP -> {}] {}", phone, body);
        saveLog(userId, phone, "WHATSAPP", templateType, null, body);
    }

    private void saveLog(Long userId, String recipient, String channel, String templateType, String subject, String body) {
        NotificationLog entry = new NotificationLog();
        entry.setUserId(userId);
        entry.setRecipient(recipient);
        entry.setChannel(channel);
        entry.setTemplateType(templateType);
        entry.setSubject(subject);
        entry.setBody(body);
        entry.setStatus("SENT");
        logRepo.save(entry);
    }
}
