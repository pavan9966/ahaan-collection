package com.ahaancollection.service;

import com.ahaancollection.config.AppProperties;
import com.ahaancollection.entity.Order;
import com.ahaancollection.entity.Product;
import com.ahaancollection.entity.Variant;
import com.ahaancollection.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AdminDashboardService {

    private final OrderRepository orderRepo;
    private final VariantRepository variantRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;
    private final CouponRepository couponRepo;
    private final ReturnRefundRepository returnRepo;
    private final AppProperties props;

    public AdminDashboardService(OrderRepository orderRepo, VariantRepository variantRepo,
                                 ProductRepository productRepo, UserRepository userRepo,
                                 CouponRepository couponRepo, ReturnRefundRepository returnRepo,
                                 AppProperties props) {
        this.orderRepo = orderRepo;
        this.variantRepo = variantRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
        this.couponRepo = couponRepo;
        this.returnRepo = returnRepo;
        this.props = props;
    }

    public Map<String, Object> getDashboardMetrics() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        List<Order> todayOrders = orderRepo.findByCreatedAtBetweenOrderByCreatedAtDesc(startOfDay, LocalDateTime.now());
        BigDecimal todaySales = todayOrders.stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus()))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long pendingShipments = orderRepo.findByStatusOrderByCreatedAtDesc("CONFIRMED").size()
                + orderRepo.findByStatusOrderByCreatedAtDesc("PACKED").size();

        BigDecimal todayReturnAmount = returnRepo.findAll().stream()
                .filter(r -> !"REJECTED".equalsIgnoreCase(r.getStatus()))
                .filter(r -> {
                    LocalDateTime ref = r.getUpdatedAt() != null ? r.getUpdatedAt() : r.getCreatedAt();
                    return ref != null && !ref.isBefore(startOfDay);
                })
                .map(r -> r.getRefundAmount() != null ? r.getRefundAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Variant> lowStockAlerts = variantRepo.findLowStockVariants(props.getStore().getLowStockThreshold());
        List<Product> topProducts = productRepo.findAll().stream()
                .sorted(Comparator.comparingInt(Product::getPopularityScore).reversed())
                .limit(5)
                .toList();

        // 7-day revenue trend (newest date first)
        List<Map<String, Object>> revenueTrend = new ArrayList<>();
        for (int i = 0; i <= 6; i++) {
            LocalDate day = LocalDate.now().minusDays(i);
            List<Order> dayOrders = orderRepo.findByCreatedAtBetweenOrderByCreatedAtDesc(
                    day.atStartOfDay(), day.plusDays(1).atStartOfDay());
            BigDecimal dayRev = dayOrders.stream()
                    .filter(o -> !"CANCELLED".equals(o.getStatus()))
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            revenueTrend.add(Map.of("date", day.toString(), "revenue", dayRev, "orders", dayOrders.size()));
        }

        return Map.of(
                "todaySales", todaySales,
                "todayOrdersCount", todayOrders.size(),
                "pendingShipments", pendingShipments,
                "todayReturnAmount", todayReturnAmount,
                "lowStockAlerts", lowStockAlerts,
                "topProducts", topProducts,
                "revenueTrend", revenueTrend
        );
    }

    public Map<String, Object> generateReport(String type, LocalDate from, LocalDate to) {
        LocalDateTime start = (from != null ? from : LocalDate.now().minusDays(30)).atStartOfDay();
        LocalDateTime end = (to != null ? to : LocalDate.now()).plusDays(1).atStartOfDay();
        List<Order> orders = orderRepo.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end);

        return switch (type.toLowerCase()) {
            case "sales" -> {
                BigDecimal gross = orders.stream()
                        .filter(o -> !"CANCELLED".equals(o.getStatus()) && !"PAYMENT_FAILED".equals(o.getStatus()))
                        .map(Order::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal refunded = orders.stream()
                        .filter(o -> !"CANCELLED".equals(o.getStatus())
                                && ("REFUNDED".equals(o.getStatus()) || "REFUNDED".equals(o.getPaymentStatus())))
                        .map(Order::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal netSales = gross.subtract(refunded).max(BigDecimal.ZERO);
                BigDecimal gst = orders.stream()
                        .filter(o -> !"CANCELLED".equals(o.getStatus())
                                && !"PAYMENT_FAILED".equals(o.getStatus())
                                && !"REFUNDED".equals(o.getStatus()))
                        .map(Order::getGstAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
                yield Map.of(
                        "type", "sales",
                        "orderCount", orders.size(),
                        "grossRevenue", gross,
                        "refundedAmount", refunded,
                        "totalSalesAmount", netSales,
                        "totalGst", gst,
                        "rows", orders
                );
            }
            case "inventory" -> Map.of("type", "inventory", "variants", variantRepo.findAll());
            case "coupons" -> Map.of("type", "coupons", "coupons", couponRepo.findAll());
            case "returns" -> Map.of("type", "returns", "returns", returnRepo.findAll());
            case "customers" -> Map.of("type", "customers", "totalUsers", userRepo.count(), "users", userRepo.findAll());
            default -> Map.of("type", "products", "products", productRepo.findAll());
        };
    }

    public String exportSalesCsv(LocalDate from, LocalDate to) {
        LocalDateTime start = (from != null ? from : LocalDate.now().minusDays(30)).atStartOfDay();
        LocalDateTime end = (to != null ? to : LocalDate.now()).plusDays(1).atStartOfDay();
        List<Order> orders = orderRepo.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end);
        StringBuilder sb = new StringBuilder("orderNumber,date,status,paymentMethod,paymentStatus,subtotal,discount,gst,total\n");
        for (Order o : orders) {
            sb.append(o.getOrderNumber()).append(",")
              .append(o.getCreatedAt().toLocalDate()).append(",")
              .append(o.getStatus()).append(",")
              .append(o.getPaymentMethod()).append(",")
              .append(o.getPaymentStatus()).append(",")
              .append(o.getSubtotal()).append(",")
              .append(o.getDiscountAmount()).append(",")
              .append(o.getGstAmount()).append(",")
              .append(o.getTotalAmount()).append("\n");
        }
        BigDecimal gross = orders.stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus()) && !"PAYMENT_FAILED".equals(o.getStatus()))
                .map(Order::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refunded = orders.stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus())
                        && ("REFUNDED".equals(o.getStatus()) || "REFUNDED".equals(o.getPaymentStatus())))
                .map(Order::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal netSales = gross.subtract(refunded).max(BigDecimal.ZERO);
        BigDecimal gst = orders.stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus())
                        && !"PAYMENT_FAILED".equals(o.getStatus())
                        && !"REFUNDED".equals(o.getStatus()))
                .map(Order::getGstAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        sb.append("\nSUMMARY,Metric,Amount\n")
          .append("SUMMARY,Gross Revenue,").append(gross).append("\n")
          .append("SUMMARY,Refunded Amount,").append(refunded).append("\n")
          .append("SUMMARY,Total Sales Amount,").append(netSales).append("\n")
          .append("SUMMARY,Total GST Collected,").append(gst).append("\n");
        return sb.toString();
    }
}
