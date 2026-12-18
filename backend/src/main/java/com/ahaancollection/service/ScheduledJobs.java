package com.ahaancollection.service;

import com.ahaancollection.config.AppProperties;
import com.ahaancollection.entity.Cart;
import com.ahaancollection.entity.StockReservation;
import com.ahaancollection.integration.NotificationService;
import com.ahaancollection.repository.CartRepository;
import com.ahaancollection.repository.StockReservationRepository;
import com.ahaancollection.repository.UserRepository;
import com.ahaancollection.repository.VariantRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Background maintenance jobs:
 * 1. Release expired checkout stock reservations (FR-13.9)
 * 2. Send abandoned cart reminders (FR-14.2)
 * 3. Purge inactive guest carts (Section 6.2)
 */
@Service
public class ScheduledJobs {

    private final StockReservationRepository reservationRepo;
    private final VariantRepository variantRepo;
    private final CartRepository cartRepo;
    private final UserRepository userRepo;
    private final NotificationService notificationService;
    private final AppProperties props;

    public ScheduledJobs(StockReservationRepository reservationRepo, VariantRepository variantRepo,
                         CartRepository cartRepo, UserRepository userRepo,
                         NotificationService notificationService, AppProperties props) {
        this.reservationRepo = reservationRepo;
        this.variantRepo = variantRepo;
        this.cartRepo = cartRepo;
        this.userRepo = userRepo;
        this.notificationService = notificationService;
        this.props = props;
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void releaseExpiredReservations() {
        List<StockReservation> expired = reservationRepo.findByReleasedFalseAndExpiresAtBefore(LocalDateTime.now());
        for (StockReservation sr : expired) {
            variantRepo.findById(sr.getVariantId()).ifPresent(v -> {
                v.setReservedStock(Math.max(0, v.getReservedStock() - sr.getQuantity()));
                variantRepo.save(v);
            });
            sr.setReleased(true);
            reservationRepo.save(sr);
        }
    }

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void processAbandonedCartsAndRetention() {
        LocalDateTime abandonedCutoff = LocalDateTime.now().minusHours(props.getStore().getAbandonedCartHours());
        List<Cart> abandoned = cartRepo.findByUpdatedAtBefore(abandonedCutoff);
        for (Cart c : abandoned) {
            if (c.getUserId() != null && !c.getItems().isEmpty()) {
                userRepo.findById(c.getUserId()).filter(u -> u.isMarketingOptIn()).ifPresent(u -> {
                    notificationService.sendEmail(u.getId(), u.getEmail(), "ABANDONED_CART",
                            "Items are waiting in your Ahaan Collection bag",
                            "Complete your order before your handpicked sarees and dresses sell out.");
                });
            }
        }

        LocalDateTime guestPurgeCutoff = LocalDateTime.now().minusDays(props.getStore().getGuestSessionRetentionDays());
        cartRepo.findByUpdatedAtBefore(guestPurgeCutoff).stream()
                .filter(c -> c.getUserId() == null)
                .forEach(cartRepo::delete);
    }
}
