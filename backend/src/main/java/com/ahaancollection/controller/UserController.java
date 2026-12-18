package com.ahaancollection.controller;

import com.ahaancollection.entity.Address;
import com.ahaancollection.entity.StitchingMeasurement;
import com.ahaancollection.security.CustomerAccessGuard;
import com.ahaancollection.security.UserPrincipal;
import com.ahaancollection.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal UserPrincipal principal) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(userService.getProfile(principal.getId()));
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@AuthenticationPrincipal UserPrincipal principal, @RequestBody Map<String, Object> req) {
        CustomerAccessGuard.requireCustomer(principal);
        Boolean optIn = req.get("marketingOptIn") != null ? Boolean.valueOf(req.get("marketingOptIn").toString()) : null;
        return ResponseEntity.ok(userService.updateProfile(
                principal.getId(),
                (String) req.get("name"),
                (String) req.get("email"),
                (String) req.get("phone"),
                optIn
        ));
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@AuthenticationPrincipal UserPrincipal principal, @RequestBody Map<String, String> req) {
        CustomerAccessGuard.requireCustomer(principal);
        userService.changePassword(principal.getId(), req.get("currentPassword"), req.get("newPassword"));
        return ResponseEntity.ok(Map.of("message", "Password updated successfully."));
    }

    @GetMapping("/addresses")
    public ResponseEntity<?> getAddresses(@AuthenticationPrincipal UserPrincipal principal) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(userService.getAddresses(principal.getId()));
    }

    @PostMapping("/addresses")
    public ResponseEntity<?> saveAddress(@AuthenticationPrincipal UserPrincipal principal, @RequestBody Address address) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(userService.saveAddress(principal.getId(), address));
    }

    @PutMapping("/addresses/{id}")
    public ResponseEntity<?> updateAddress(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id, @RequestBody Address address) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(userService.updateAddress(principal.getId(), id, address));
    }

    @DeleteMapping("/addresses/{id}")
    public ResponseEntity<?> deleteAddress(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        CustomerAccessGuard.requireCustomer(principal);
        userService.deleteAddress(principal.getId(), id);
        return ResponseEntity.ok(Map.of("message", "Address removed."));
    }

    @GetMapping("/measurements")
    public ResponseEntity<?> getMeasurements(@AuthenticationPrincipal UserPrincipal principal) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(userService.getMeasurements(principal.getId()));
    }

    @PostMapping("/measurements")
    public ResponseEntity<?> saveMeasurement(@AuthenticationPrincipal UserPrincipal principal, @RequestBody StitchingMeasurement m) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(userService.saveMeasurement(principal.getId(), m));
    }

    @DeleteMapping("/measurements/{id}")
    public ResponseEntity<?> deleteMeasurement(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        CustomerAccessGuard.requireCustomer(principal);
        userService.deleteMeasurement(principal.getId(), id);
        return ResponseEntity.ok(Map.of("message", "Measurement profile deleted."));
    }

    @GetMapping("/loyalty")
    public ResponseEntity<?> getLoyalty(@AuthenticationPrincipal UserPrincipal principal) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(userService.getLoyaltySummary(principal.getId()));
    }

    @DeleteMapping("/account")
    public ResponseEntity<?> deleteAccount(@AuthenticationPrincipal UserPrincipal principal) {
        CustomerAccessGuard.requireCustomer(principal);
        userService.deleteAndAnonymizeAccount(principal.getId());
        return ResponseEntity.ok(Map.of("message", "Your account has been deleted and personal data anonymized."));
    }
}
