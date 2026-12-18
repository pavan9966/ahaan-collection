package com.ahaancollection.service;

import com.ahaancollection.config.AppProperties;
import com.ahaancollection.entity.*;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.integration.NotificationService;
import com.ahaancollection.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * FR-13.7 – FR-13.9: Prevents overselling via checkout stock reservations,
 * decrements stock on confirmation, restores on cancellation/approved return,
 * and triggers low-stock / back-in-stock alerts.
 */
@Service
public class InventoryService {

    private final VariantRepository variantRepo;
    private final StockReservationRepository reservationRepo;
    private final StockAlertRepository stockAlertRepo;
    private final NotificationService notificationService;
    private final AppProperties props;

    public InventoryService(VariantRepository variantRepo, StockReservationRepository reservationRepo,
                            StockAlertRepository stockAlertRepo, NotificationService notificationService,
                            AppProperties props) {
        this.variantRepo = variantRepo;
        this.reservationRepo = reservationRepo;
        this.stockAlertRepo = stockAlertRepo;
        this.notificationService = notificationService;
        this.props = props;
    }

    @Transactional
    public StockReservation reserveForCheckout(Long variantId, Long cartId, Long orderId, int qty) {
        Variant v = variantRepo.findById(variantId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Variant not found."));
        if (v.getAvailableStock() < qty) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Insufficient stock for " + v.getProduct().getName() + " (" + v.getColour() + "). Available: " + v.getAvailableStock());
        }
        v.setReservedStock(v.getReservedStock() + qty);
        variantRepo.save(v);

        StockReservation sr = new StockReservation();
        sr.setVariantId(variantId);
        sr.setCartId(cartId);
        sr.setOrderId(orderId);
        sr.setQuantity(qty);
        sr.setExpiresAt(LocalDateTime.now().plusMinutes(props.getStore().getStockReservationMinutes()));
        return reservationRepo.save(sr);
    }

    @Transactional
    public void commitReservationForOrder(Long orderId) {
        List<StockReservation> reservations = reservationRepo.findByOrderIdAndReleasedFalse(orderId);
        for (StockReservation sr : reservations) {
            Variant v = variantRepo.findById(sr.getVariantId()).orElse(null);
            if (v != null) {
                v.setStock(Math.max(0, v.getStock() - sr.getQuantity()));
                v.setReservedStock(Math.max(0, v.getReservedStock() - sr.getQuantity()));
                variantRepo.save(v);

                if (v.getAvailableStock() <= props.getStore().getLowStockThreshold()) {
                    notificationService.sendEmail(null, props.getStore().getSupportEmail(), "LOW_STOCK_ALERT",
                            "Low Stock Alert: " + v.getSku(),
                            "SKU " + v.getSku() + " has only " + v.getAvailableStock() + " units left.");
                }
            }
            sr.setReleased(true);
            reservationRepo.save(sr);
        }
    }

    @Transactional
    public void releaseReservationsForOrder(Long orderId) {
        List<StockReservation> reservations = reservationRepo.findByOrderIdAndReleasedFalse(orderId);
        for (StockReservation sr : reservations) {
            variantRepo.findById(sr.getVariantId()).ifPresent(v -> {
                v.setReservedStock(Math.max(0, v.getReservedStock() - sr.getQuantity()));
                variantRepo.save(v);
            });
            sr.setReleased(true);
            reservationRepo.save(sr);
        }
    }

    @Transactional
    public void restoreStock(Long variantId, int qty) {
        Variant v = variantRepo.findById(variantId).orElse(null);
        if (v == null) return;
        boolean wasOutOfStock = v.getAvailableStock() == 0;
        v.setStock(v.getStock() + qty);
        variantRepo.save(v);

        if (wasOutOfStock && v.getAvailableStock() > 0) {
            notifyBackInStock(v);
        }
    }

    @Transactional
    public void subscribeBackInStock(Long variantId, String email, Long userId) {
        StockAlert alert = new StockAlert();
        alert.setVariantId(variantId);
        alert.setEmail(email.trim().toLowerCase());
        alert.setUserId(userId);
        stockAlertRepo.save(alert);
    }

    private void notifyBackInStock(Variant v) {
        List<StockAlert> alerts = stockAlertRepo.findByVariantIdAndNotifiedFalse(v.getId());
        for (StockAlert alert : alerts) {
            notificationService.sendEmail(alert.getUserId(), alert.getEmail(), "BACK_IN_STOCK",
                    v.getProduct().getName() + " is back in stock!",
                    "Good news! " + v.getProduct().getName() + " (" + v.getColour() + ") is available again.");
            alert.setNotified(true);
            stockAlertRepo.save(alert);
        }
    }
}
