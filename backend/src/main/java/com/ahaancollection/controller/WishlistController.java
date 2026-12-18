package com.ahaancollection.controller;

import com.ahaancollection.security.CustomerAccessGuard;
import com.ahaancollection.security.UserPrincipal;
import com.ahaancollection.service.WishlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public ResponseEntity<?> list(@AuthenticationPrincipal UserPrincipal principal) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(wishlistService.getUserWishlist(principal.getId()));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<?> add(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long productId) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(wishlistService.add(principal.getId(), productId));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<?> remove(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long productId) {
        CustomerAccessGuard.requireCustomer(principal);
        wishlistService.remove(principal.getId(), productId);
        return ResponseEntity.ok(Map.of("message", "Removed from wishlist."));
    }
}
