package com.ahaancollection.controller;

import com.ahaancollection.security.CustomerAccessGuard;
import com.ahaancollection.security.UserPrincipal;
import com.ahaancollection.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<?> getCart(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(cartService.getCartSummary(principal != null ? principal.getId() : null, sessionId));
    }

    @PostMapping("/items")
    public ResponseEntity<?> addItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @RequestBody Map<String, Object> req
    ) {
        CustomerAccessGuard.requireCustomer(principal);
        Long variantId = Long.valueOf(req.get("variantId").toString());
        int qty = Integer.parseInt(req.getOrDefault("quantity", 1).toString());
        boolean fallPico = Boolean.parseBoolean(req.getOrDefault("fallPicoSelected", false).toString());
        boolean petticoat = Boolean.parseBoolean(req.getOrDefault("petticoatSelected", false).toString());
        boolean customStitching = Boolean.parseBoolean(req.getOrDefault("customStitchingSelected", false).toString());
        String notes = (String) req.get("stitchingNotes");
        return ResponseEntity.ok(cartService.addItem(
                principal != null ? principal.getId() : null, sessionId,
                variantId, qty, fallPico, petticoat, customStitching, notes));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<?> updateQuantity(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @PathVariable Long itemId,
            @RequestBody Map<String, Integer> req
    ) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(cartService.updateItemQuantity(
                principal != null ? principal.getId() : null, sessionId, itemId, req.get("quantity")));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<?> removeItem(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @PathVariable Long itemId
    ) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(cartService.removeItem(
                principal != null ? principal.getId() : null, sessionId, itemId));
    }

    @PostMapping("/items/{itemId}/move-to-wishlist")
    public ResponseEntity<?> moveToWishlist(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long itemId
    ) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(cartService.moveToWishlist(principal != null ? principal.getId() : null, itemId));
    }

    @PostMapping("/coupon")
    public ResponseEntity<?> applyCoupon(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
            @RequestBody Map<String, String> req
    ) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(cartService.applyCoupon(
                principal != null ? principal.getId() : null, sessionId, req.get("code")));
    }
}
