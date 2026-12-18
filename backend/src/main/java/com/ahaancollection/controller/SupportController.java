package com.ahaancollection.controller;

import com.ahaancollection.security.UserPrincipal;
import com.ahaancollection.service.SupportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @PostMapping("/tickets")
    public ResponseEntity<?> createTicket(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody Map<String, String> req
    ) {
        return ResponseEntity.ok(supportService.createTicket(
                principal != null ? principal.getId() : null,
                req.get("orderNumber"),
                req.get("name"),
                req.get("email"),
                req.get("phone"),
                req.get("subject"),
                req.get("message")
        ));
    }

    @GetMapping("/tickets/my")
    public ResponseEntity<?> myTickets(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(supportService.getUserTickets(principal.getId()));
    }

    @GetMapping("/tickets/{ticketNumber}")
    public ResponseEntity<?> getTicket(@PathVariable String ticketNumber) {
        return ResponseEntity.ok(supportService.getByNumber(ticketNumber));
    }
}
