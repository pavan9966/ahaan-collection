package com.ahaancollection.service;

import com.ahaancollection.entity.*;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    private final UserRepository userRepo;
    private final AddressRepository addressRepo;
    private final StitchingMeasurementRepository measurementRepo;
    private final LoyaltyAccountRepository loyaltyRepo;
    private final LoyaltyTransactionRepository loyaltyTxRepo;
    private final OrderRepository orderRepo;
    private final LoyaltyReleaseService loyaltyReleaseService;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepo, AddressRepository addressRepo,
                       StitchingMeasurementRepository measurementRepo, LoyaltyAccountRepository loyaltyRepo,
                       LoyaltyTransactionRepository loyaltyTxRepo, OrderRepository orderRepo,
                       LoyaltyReleaseService loyaltyReleaseService, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.addressRepo = addressRepo;
        this.measurementRepo = measurementRepo;
        this.loyaltyRepo = loyaltyRepo;
        this.loyaltyTxRepo = loyaltyTxRepo;
        this.orderRepo = orderRepo;
        this.loyaltyReleaseService = loyaltyReleaseService;
        this.passwordEncoder = passwordEncoder;
    }

    public User getProfile(Long userId) {
        return userRepo.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
    }

    @Transactional
    public User updateProfile(Long userId, String name, String email, String phone, Boolean marketingOptIn) {
        User user = getProfile(userId);
        if (name != null && !name.isBlank()) user.setName(name.trim());
        if (email != null && !email.isBlank() && !email.equalsIgnoreCase(user.getEmail())) {
            if (userRepo.existsByEmail(email.trim().toLowerCase())) {
                throw new ApiException(HttpStatus.CONFLICT, "Email already in use.");
            }
            user.setEmail(email.trim().toLowerCase());
        }
        if (phone != null && !phone.isBlank() && !phone.equals(user.getPhone())) {
            String cleanPhone = phone.trim();
            if (!cleanPhone.matches("^[0-9]{10}$")) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Mobile number must be exactly 10 digits.");
            }
            if (userRepo.existsByPhone(cleanPhone)) {
                throw new ApiException(HttpStatus.CONFLICT, "Phone already in use.");
            }
            user.setPhone(cleanPhone);
        }
        if (marketingOptIn != null) user.setMarketingOptIn(marketingOptIn);
        return userRepo.save(user);
    }

    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = getProfile(userId);
        if (user.getPasswordHash() != null && !passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepo.save(user);
    }

    public List<Address> getAddresses(Long userId) {
        return addressRepo.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId);
    }

    @Transactional
    public Address saveAddress(Long userId, Address addr) {
        if (addr.getPhone() == null || !addr.getPhone().trim().matches("^[0-9]{10}$")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mobile number must be exactly 10 digits.");
        }
        addr.setPhone(addr.getPhone().trim());
        addr.setUserId(userId);
        if (addr.isDefault()) {
            List<Address> existing = addressRepo.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId);
            for (Address a : existing) {
                if (a.getType().equals(addr.getType()) && a.isDefault()) {
                    a.setDefault(false);
                    addressRepo.save(a);
                }
            }
        }
        return addressRepo.save(addr);
    }

    @Transactional
    public Address updateAddress(Long userId, Long addressId, Address updated) {
        if (updated.getPhone() == null || !updated.getPhone().trim().matches("^[0-9]{10}$")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mobile number must be exactly 10 digits.");
        }
        Address existing = addressRepo.findById(addressId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Address not found."));
        if (!existing.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Cannot edit another user's address.");
        }
        existing.setName(updated.getName());
        existing.setPhone(updated.getPhone().trim());
        existing.setLine1(updated.getLine1());
        existing.setLine2(updated.getLine2());
        existing.setCity(updated.getCity());
        existing.setState(updated.getState());
        existing.setPincode(updated.getPincode());
        existing.setType(updated.getType() != null ? updated.getType() : existing.getType());
        existing.setDefault(updated.isDefault());

        if (existing.isDefault()) {
            List<Address> all = addressRepo.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId);
            for (Address a : all) {
                if (!a.getId().equals(existing.getId()) && a.getType().equals(existing.getType()) && a.isDefault()) {
                    a.setDefault(false);
                    addressRepo.save(a);
                }
            }
        }
        return addressRepo.save(existing);
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address addr = addressRepo.findById(addressId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Address not found."));
        if (!addr.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Cannot delete another user's address.");
        }
        boolean wasDefault = addr.isDefault();
        String type = addr.getType();
        addressRepo.delete(addr);

        if (wasDefault) {
            addressRepo.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId).stream()
                    .filter(a -> type.equals(a.getType()))
                    .findFirst()
                    .ifPresent(next -> {
                        next.setDefault(true);
                        addressRepo.save(next);
                    });
        }
    }

    public List<StitchingMeasurement> getMeasurements(Long userId) {
        return measurementRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public StitchingMeasurement saveMeasurement(Long userId, StitchingMeasurement m) {
        m.setUserId(userId);
        return measurementRepo.save(m);
    }

    @Transactional
    public void deleteMeasurement(Long userId, Long id) {
        StitchingMeasurement m = measurementRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Measurement profile not found."));
        if (!m.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Access denied.");
        }
        measurementRepo.delete(m);
    }

    public Map<String, Object> getLoyaltySummary(Long userId) {
        loyaltyReleaseService.releaseEligibleLoyaltyPointsForUser(userId);
        LoyaltyAccount account = loyaltyRepo.findByUserId(userId).orElseGet(() -> {
            LoyaltyAccount fresh = new LoyaltyAccount();
            fresh.setUserId(userId);
            fresh.setReferralCode("AHN" + userId);
            return loyaltyRepo.save(fresh);
        });
        List<LoyaltyTransaction> txs = loyaltyTxRepo.findByLoyaltyAccountIdOrderByCreatedAtDesc(account.getId());

        List<Order> userOrders = orderRepo.findByUserIdOrderByCreatedAtDesc(userId);
        int pendingPoints = 0;
        List<Map<String, Object>> pendingOrders = new ArrayList<>();
        List<Map<String, Object>> voidedOrders = new ArrayList<>();

        for (Order o : userOrders) {
            if (o.isLoyaltyPointsCredited()) continue;
            String st = o.getStatus();
            if ("CANCELLED".equals(st) || "RETURNED".equals(st) || "REFUNDED".equals(st)) {
                int potential = o.getTotalAmount() != null
                        ? o.getTotalAmount().divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN).intValue()
                        : 0;
                if (potential > 0) {
                    Map<String, Object> v = new LinkedHashMap<>();
                    v.put("orderNumber", o.getOrderNumber());
                    v.put("status", st);
                    v.put("voidedPoints", potential);
                    voidedOrders.add(v);
                }
                continue;
            }
            if (o.getLoyaltyPointsEarned() > 0) {
                pendingPoints += o.getLoyaltyPointsEarned();
                Map<String, Object> p = new LinkedHashMap<>();
                p.put("orderNumber", o.getOrderNumber());
                p.put("status", st);
                p.put("pendingPoints", o.getLoyaltyPointsEarned());
                p.put("deliveredAt", o.getDeliveredAt());
                p.put("returnWindowEndDate", o.getReturnWindowEndDate());
                pendingOrders.add(p);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("account", account);
        result.put("transactions", txs);
        result.put("pendingPoints", pendingPoints);
        result.put("pendingOrders", pendingOrders);
        result.put("voidedOrders", voidedOrders);
        return result;
    }

    /**
     * FR-2.5 & Section 6.2: Anonymize personal data on account deletion request
     * while preserving financial/order records for tax law compliance.
     */
    @Transactional
    public void deleteAndAnonymizeAccount(Long userId) {
        User user = getProfile(userId);
        user.setName("Deleted User #" + user.getId());
        user.setEmail("deleted_" + user.getId() + "@anonymized.local");
        user.setPhone(null);
        user.setPasswordHash(null);
        user.setStatus("DELETED");
        user.setAnonymized(true);
        user.setMarketingOptIn(false);
        userRepo.save(user);

        List<Address> addresses = addressRepo.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId);
        addressRepo.deleteAll(addresses);
    }
}
