package com.ahaancollection.service;

import com.ahaancollection.entity.*;
import com.ahaancollection.repository.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoyaltyReleaseService {

    private static final int RETURN_WINDOW_DAYS = 7;

    private final OrderRepository orderRepo;
    private final ReturnRefundRepository returnRepo;
    private final LoyaltyAccountRepository loyaltyRepo;
    private final LoyaltyTransactionRepository loyaltyTxRepo;

    public LoyaltyReleaseService(
            OrderRepository orderRepo,
            ReturnRefundRepository returnRepo,
            LoyaltyAccountRepository loyaltyRepo,
            LoyaltyTransactionRepository loyaltyTxRepo
    ) {
        this.orderRepo = orderRepo;
        this.returnRepo = returnRepo;
        this.loyaltyRepo = loyaltyRepo;
        this.loyaltyTxRepo = loyaltyTxRepo;
    }

    @Scheduled(fixedDelay = 3600000)
    @Transactional
    public void scheduledReleaseEligiblePoints() {
        releaseEligibleLoyaltyPoints();
    }

    @Transactional
    public int releaseEligibleLoyaltyPoints() {
        List<Order> candidates = orderRepo.findByLoyaltyPointsCreditedFalseAndLoyaltyPointsEarnedGreaterThan(0);
        int creditedOrders = 0;
        for (Order order : candidates) {
            if (tryReleaseOrderPoints(order)) {
                creditedOrders++;
            }
        }
        return creditedOrders;
    }

    @Transactional
    public int releaseEligibleLoyaltyPointsForUser(Long userId) {
        if (userId == null) return 0;
        List<Order> candidates = orderRepo.findByUserIdAndLoyaltyPointsCreditedFalseAndLoyaltyPointsEarnedGreaterThan(userId, 0);
        int creditedOrders = 0;
        for (Order order : candidates) {
            if (tryReleaseOrderPoints(order)) {
                creditedOrders++;
            }
        }
        return creditedOrders;
    }

    private boolean tryReleaseOrderPoints(Order order) {
        if (order == null || order.isLoyaltyPointsCredited() || order.getUserId() == null) {
            return false;
        }
        String status = order.getStatus();
        if ("CANCELLED".equals(status) || "RETURNED".equals(status) || "REFUNDED".equals(status)) {
            order.setLoyaltyPointsEarned(0);
            orderRepo.save(order);
            return false;
        }
        if (!"DELIVERED".equals(status) && !"PARTIALLY_RETURNED".equals(status)) {
            return false;
        }

        LocalDateTime deliveredRef = order.getDeliveredAt() != null ? order.getDeliveredAt() : order.getUpdatedAt();
        if (deliveredRef == null || deliveredRef.plusDays(RETURN_WINDOW_DAYS).isAfter(LocalDateTime.now())) {
            return false;
        }

        // Hold points if any return/exchange request is still pending or approved-awaiting-refund
        BigDecimal refundedSum = BigDecimal.ZERO;
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                for (ReturnRefund rr : returnRepo.findByOrderItemId(item.getId())) {
                    String rs = rr.getStatus();
                    if ("PENDING".equals(rs) || "REQUESTED".equals(rs) || "APPROVED".equals(rs)) {
                        return false;
                    }
                    if ("APPROVED_REFUNDED_TO_SOURCE".equals(rs)
                            || "APPROVED_REFUNDED_TO_STORE_CREDIT".equals(rs)
                            || "REFUNDED".equals(rs)) {
                        if (rr.getRefundAmount() != null) {
                            refundedSum = refundedSum.add(rr.getRefundAmount());
                        }
                    }
                }
            }
        }

        BigDecimal netPaid = (order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO)
                .subtract(refundedSum)
                .max(BigDecimal.ZERO);
        int eligiblePoints = netPaid.divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN).intValue();
        order.setLoyaltyPointsEarned(eligiblePoints);
        if (eligiblePoints <= 0) {
            orderRepo.save(order);
            return false;
        }

        order.setLoyaltyPointsCredited(true);
        orderRepo.save(order);

        loyaltyRepo.findByUserId(order.getUserId()).ifPresent(la -> {
            la.setPointsBalance(la.getPointsBalance() + eligiblePoints);
            loyaltyRepo.save(la);
            LoyaltyTransaction tx = new LoyaltyTransaction();
            tx.setLoyaltyAccountId(la.getId());
            tx.setPointsDelta(eligiblePoints);
            tx.setDescription("Earned " + eligiblePoints + " pts for order " + order.getOrderNumber() + " (return window closed)");
            loyaltyTxRepo.save(tx);
        });
        return true;
    }
}
