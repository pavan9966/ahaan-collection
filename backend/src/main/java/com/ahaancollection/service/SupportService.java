package com.ahaancollection.service;

import com.ahaancollection.entity.SupportTicket;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.integration.NotificationService;
import com.ahaancollection.repository.SupportTicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupportService {

    private final SupportTicketRepository ticketRepo;
    private final NotificationService notificationService;

    public SupportService(SupportTicketRepository ticketRepo, NotificationService notificationService) {
        this.ticketRepo = ticketRepo;
        this.notificationService = notificationService;
    }

    @Transactional
    public SupportTicket createTicket(Long userId, String orderNumber, String name, String email, String phone, String subject, String message) {
        SupportTicket t = new SupportTicket();
        t.setTicketNumber("TKT-" + System.currentTimeMillis() % 1000000);
        t.setUserId(userId);
        t.setOrderNumber(orderNumber);
        t.setName(name);
        t.setEmail(email);
        t.setPhone(phone);
        t.setSubject(subject);
        t.setMessage(message);
        t.setStatus("OPEN");
        SupportTicket saved = ticketRepo.save(t);
        notificationService.sendEmail(userId, email, "SUPPORT_TICKET",
                "Ticket Received: " + saved.getTicketNumber(),
                "Thank you for contacting Ahaan Collection Care. Your ticket " + saved.getTicketNumber() + " is open.");
        return saved;
    }

    public List<SupportTicket> getUserTickets(Long userId) {
        return ticketRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public SupportTicket getByNumber(String ticketNumber) {
        return ticketRepo.findByTicketNumber(ticketNumber)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Support ticket not found."));
    }
}
