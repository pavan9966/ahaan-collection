package com.ahaancollection.controller;

import com.ahaancollection.entity.*;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.integration.MediaStorageService;
import com.ahaancollection.repository.*;
import com.ahaancollection.security.UserPrincipal;
import com.ahaancollection.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminDashboardService dashboardService;
    private final CatalogService catalogService;
    private final OrderService orderService;
    private final ReviewService reviewService;
    private final MediaStorageService mediaService;
    private final InvoiceService invoiceService;
    private final AuditService auditService;
    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;
    private final OrderRepository orderRepo;
    private final UserRepository userRepo;
    private final CouponRepository couponRepo;
    private final SaleEventRepository saleEventRepo;
    private final BannerPageRepository bannerRepo;
    private final ReturnRefundRepository returnRepo;
    private final OrderItemRepository orderItemRepo;
    private final AuditLogRepository auditLogRepo;
    private final ServiceablePincodeRepository pincodeRepo;
    private final ShippingRuleRepository shippingRuleRepo;
    private final VariantRepository variantRepo;
    private final SupportTicketRepository supportTicketRepo;
    private final PasswordEncoder passwordEncoder;

    private static final Set<Role> STAFF_ROLES = Set.of(
            Role.OWNER, Role.CATALOGUE_MANAGER, Role.ORDER_STAFF, Role.MARKETING_MANAGER
    );
    private static final Set<Role> ASSIGNABLE_STAFF_ROLES = Set.of(
            Role.CATALOGUE_MANAGER, Role.ORDER_STAFF, Role.MARKETING_MANAGER
    );

    public AdminController(AdminDashboardService dashboardService, CatalogService catalogService,
                           OrderService orderService, ReviewService reviewService,
                           MediaStorageService mediaService, InvoiceService invoiceService, AuditService auditService,
                           ProductRepository productRepo, CategoryRepository categoryRepo,
                           OrderRepository orderRepo, UserRepository userRepo,
                           CouponRepository couponRepo, SaleEventRepository saleEventRepo,
                           BannerPageRepository bannerRepo, ReturnRefundRepository returnRepo,
                           OrderItemRepository orderItemRepo,
                           AuditLogRepository auditLogRepo, ServiceablePincodeRepository pincodeRepo,
                           ShippingRuleRepository shippingRuleRepo, VariantRepository variantRepo,
                           SupportTicketRepository supportTicketRepo, PasswordEncoder passwordEncoder) {
        this.dashboardService = dashboardService;
        this.catalogService = catalogService;
        this.orderService = orderService;
        this.reviewService = reviewService;
        this.mediaService = mediaService;
        this.invoiceService = invoiceService;
        this.auditService = auditService;
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
        this.orderRepo = orderRepo;
        this.userRepo = userRepo;
        this.couponRepo = couponRepo;
        this.saleEventRepo = saleEventRepo;
        this.bannerRepo = bannerRepo;
        this.returnRepo = returnRepo;
        this.orderItemRepo = orderItemRepo;
        this.auditLogRepo = auditLogRepo;
        this.pincodeRepo = pincodeRepo;
        this.shippingRuleRepo = shippingRuleRepo;
        this.variantRepo = variantRepo;
        this.supportTicketRepo = supportTicketRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard() {
        return ResponseEntity.ok(dashboardService.getDashboardMetrics());
    }

    // --- Catalogue Management (OWNER, CATALOGUE_MANAGER) ---
    @GetMapping("/products")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER')")
    public ResponseEntity<?> listAllProducts() {
        return ResponseEntity.ok(productRepo.findAll().stream()
                .filter(p -> !"DELETED".equals(p.getStatus()))
                .sorted(Comparator.comparing(Product::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Product::getId, Comparator.nullsLast(Comparator.naturalOrder()))
                        .reversed())
                .toList());
    }

    @PostMapping("/products")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER')")
    public ResponseEntity<?> saveProduct(@RequestBody Product product, @RequestParam Long categoryId) {
        return ResponseEntity.ok(catalogService.saveProduct(product, categoryId));
    }

    @PatchMapping("/products/{id}/status")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER')")
    public ResponseEntity<?> updateProductStatus(@PathVariable Long id, @RequestBody Map<String, String> req) {
        return ResponseEntity.ok(catalogService.updateProductStatus(id, req.get("status")));
    }

    @PatchMapping("/variants/{variantId}/stock")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER')")
    public ResponseEntity<?> updateVariantStock(@PathVariable Long variantId, @RequestBody Map<String, Integer> req) {
        return ResponseEntity.ok(catalogService.updateVariantStock(variantId, req.get("stock")));
    }

    @PostMapping("/products/{productId}/media")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER')")
    public ResponseEntity<?> addProductMedia(@PathVariable Long productId, @RequestBody Map<String, String> req) {
        return ResponseEntity.ok(catalogService.addProductMedia(
                productId, req.get("url"), req.get("mediaType"), req.get("altText")));
    }

    @DeleteMapping("/media/{mediaId}")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER')")
    public ResponseEntity<?> deleteProductMedia(@PathVariable Long mediaId) {
        catalogService.deleteProductMedia(mediaId);
        return ResponseEntity.ok(Map.of("message", "Media removed."));
    }

    @PostMapping("/products/{id}/duplicate")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER')")
    public ResponseEntity<?> duplicateProduct(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.duplicateProduct(id));
    }

    @DeleteMapping("/products/{id}")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER')")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        String message = catalogService.deleteProduct(id);
        return ResponseEntity.ok(Map.of("message", message));
    }

    @PostMapping("/products/import-csv")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER')")
    public ResponseEntity<?> importCsv(@RequestParam("file") MultipartFile file) {
        int count = catalogService.importProductsCsv(file);
        return ResponseEntity.ok(Map.of("importedCount", count));
    }

    @GetMapping("/products/export-csv")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER')")
    public ResponseEntity<String> exportCsv() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ahaan-collection-products.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(catalogService.exportProductsCsv());
    }

    @PostMapping("/media/upload")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER', 'MARKETING_MANAGER')")
    public ResponseEntity<?> uploadMedia(@RequestParam("file") MultipartFile file, @RequestParam(defaultValue = "products") String folder) {
        return ResponseEntity.ok(Map.of("url", mediaService.storeMedia(file, folder)));
    }

    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER')")
    public ResponseEntity<?> saveCategory(@RequestBody Category category) {
        return ResponseEntity.ok(catalogService.saveCategory(category));
    }

    @DeleteMapping("/categories/{id}")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER')")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        catalogService.deleteCategory(id);
        return ResponseEntity.ok(Map.of("message", "Category deleted."));
    }

    // --- Order & Return Management (OWNER, ORDER_STAFF) ---
    private void populateOrderReturnMeta(Order order) {
        orderService.populateItemReturnMetadata(order);
    }

    @GetMapping("/orders")
    @PreAuthorize("hasAnyRole('OWNER', 'ORDER_STAFF')")
    public ResponseEntity<?> listOrders(@RequestParam(required = false) String status) {
        List<Order> orders = (status != null && !status.isBlank())
                ? orderRepo.findByStatusOrderByCreatedAtDesc(status)
                : orderRepo.findAll().stream()
                        .sorted(Comparator.comparing(Order::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                                .thenComparing(Order::getId, Comparator.nullsLast(Comparator.naturalOrder()))
                                .reversed())
                        .toList();
        orders.forEach(this::populateOrderReturnMeta);
        return ResponseEntity.ok(orders);
    }

    @PatchMapping("/orders/{orderNumber}/status")
    @PreAuthorize("hasAnyRole('OWNER', 'ORDER_STAFF')")
    public ResponseEntity<?> updateOrderStatus(@PathVariable String orderNumber, @RequestBody Map<String, String> req) {
        return ResponseEntity.ok(orderService.updateOrderStatusByAdmin(orderNumber, req.get("status"), req.get("internalNotes")));
    }

    @GetMapping("/orders/{orderNumber}/packing-slip")
    @PreAuthorize("hasAnyRole('OWNER', 'ORDER_STAFF')")
    public ResponseEntity<byte[]> packingSlip(@PathVariable String orderNumber) {
        Order order = orderRepo.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found."));
        if (Set.of("CANCELLED", "RETURN_REQUESTED", "RETURNED", "RETURNED_APPROVED", "REFUNDED").contains(order.getStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Fulfillment documents cannot be generated for cancelled or return-stage orders.");
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=packing-slip-" + orderNumber + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(invoiceService.generatePackingSlipPdf(order));
    }

    @GetMapping("/orders/{orderNumber}/shipping-label")
    @PreAuthorize("hasAnyRole('OWNER', 'ORDER_STAFF')")
    public ResponseEntity<byte[]> shippingLabel(@PathVariable String orderNumber) {
        Order order = orderRepo.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found."));
        if (Set.of("CANCELLED", "RETURN_REQUESTED", "RETURNED", "RETURNED_APPROVED", "REFUNDED").contains(order.getStatus())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Fulfillment documents cannot be generated for cancelled or return-stage orders.");
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=shipping-label-" + orderNumber + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(invoiceService.generateShippingLabelPdf(order));
    }

    @GetMapping("/returns")
    @PreAuthorize("hasAnyRole('OWNER', 'ORDER_STAFF')")
    public ResponseEntity<?> listReturns() {
        return ResponseEntity.ok(returnRepo.findAll().stream()
                .sorted(Comparator.comparing(ReturnRefund::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(ReturnRefund::getId, Comparator.nullsLast(Comparator.naturalOrder()))
                        .reversed())
                .map(r -> {
            OrderItem item = orderItemRepo.findById(r.getOrderItemId()).orElse(null);
            Order order = item != null ? item.getOrder() : null;
            int retQty = r.getReturnQuantity() != null ? r.getReturnQuantity() : (item != null ? item.getQuantity() : 1);
            return Map.ofEntries(
                    Map.entry("id", r.getId()),
                    Map.entry("orderItemId", r.getOrderItemId()),
                    Map.entry("orderId", order != null ? order.getId() : 0L),
                    Map.entry("orderNumber", order != null ? order.getOrderNumber() : "N/A"),
                    Map.entry("orderStatus", order != null ? order.getStatus() : ""),
                    Map.entry("paymentMethod", order != null ? order.getPaymentMethod() : ""),
                    Map.entry("productName", item != null ? item.getProductName() : ""),
                    Map.entry("sku", item != null ? item.getSku() : ""),
                    Map.entry("size", item != null ? item.getSize() : ""),
                    Map.entry("colour", item != null ? item.getColour() : ""),
                    Map.entry("quantity", item != null ? item.getQuantity() : 1),
                    Map.entry("returnQuantity", retQty),
                    Map.entry("unitPrice", item != null && item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO),
                    Map.entry("imageUrl", item != null && item.getImageUrl() != null ? item.getImageUrl() : ""),
                    Map.entry("requestType", r.getRequestType()),
                    Map.entry("reason", r.getReason()),
                    Map.entry("photoUrlsJson", r.getPhotoUrlsJson() != null ? r.getPhotoUrlsJson() : ""),
                    Map.entry("status", r.getStatus()),
                    Map.entry("grossAmount", r.getGrossAmount() != null
                            ? r.getGrossAmount()
                            : (item != null && item.getUnitPrice() != null
                                    ? item.getUnitPrice().multiply(BigDecimal.valueOf(retQty))
                                    : r.getRefundAmount())),
                    Map.entry("couponDeduction", r.getCouponDeduction() != null ? r.getCouponDeduction() : BigDecimal.ZERO),
                    Map.entry("couponCode", order != null && order.getCouponCode() != null ? order.getCouponCode() : ""),
                    Map.entry("refundAmount", r.getRefundAmount()),
                    Map.entry("refundMethod", r.getRefundMethod() != null ? r.getRefundMethod() : "ORIGINAL_SOURCE"),
                    Map.entry("adminNotes", r.getAdminNotes() != null ? r.getAdminNotes() : "")
            );
        }).toList());
    }

    @PatchMapping("/returns/{id}")
    @PreAuthorize("hasAnyRole('OWNER', 'ORDER_STAFF')")
    public ResponseEntity<?> processReturn(@PathVariable Long id, @RequestBody Map<String, Object> req) {
        BigDecimal amt = req.get("refundAmount") != null ? new BigDecimal(req.get("refundAmount").toString()) : null;
        return ResponseEntity.ok(orderService.processReturnByAdmin(
                id, (String) req.get("status"), (String) req.get("refundMethod"), amt, (String) req.get("adminNotes")));
    }

    // --- Customer Management (OWNER, ORDER_STAFF) ---
    @GetMapping("/customers")
    @PreAuthorize("hasAnyRole('OWNER', 'ORDER_STAFF')")
    public ResponseEntity<?> listCustomers() {
        return ResponseEntity.ok(userRepo.findAll().stream()
                .filter(u -> u.getRole() == Role.CUSTOMER && !"DELETED".equals(u.getStatus()))
                .sorted(Comparator.comparing(User::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(User::getId, Comparator.nullsLast(Comparator.naturalOrder()))
                        .reversed())
                .map(u -> {
                    var userOrders = orderRepo.findByUserIdOrderByCreatedAtDesc(u.getId());
                    BigDecimal ltv = orderService.calculateCustomerLifetimeValue(u.getId());
                    return Map.of(
                            "id", u.getId(),
                            "name", u.getName(),
                            "email", u.getEmail() != null ? u.getEmail() : "",
                            "phone", u.getPhone() != null ? u.getPhone() : "",
                            "role", u.getRole().name(),
                            "status", u.getStatus(),
                            "orderCount", userOrders.size(),
                            "lifetimeValue", ltv
                    );
                }).toList());
    }

    @PatchMapping("/customers/{id}/status")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<?> updateCustomerStatus(@PathVariable Long id, @RequestBody Map<String, String> req) {
        User u = userRepo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        if (u.getRole() != Role.CUSTOMER) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Admin and staff accounts cannot be managed from the Customers tab.");
        }
        u.setStatus(req.get("status"));
        userRepo.save(u);
        auditService.log("UPDATE_CUSTOMER_STATUS", "User", String.valueOf(id), "Status -> " + u.getStatus());
        return ResponseEntity.ok(u);
    }

    // --- Promotions, CMS & Reviews (OWNER, MARKETING_MANAGER) ---
    @GetMapping("/coupons")
    @PreAuthorize("hasAnyRole('OWNER', 'MARKETING_MANAGER')")
    public ResponseEntity<?> listCoupons() {
        return ResponseEntity.ok(couponRepo.findAll().stream()
                .sorted(Comparator.comparing(Coupon::getId, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList());
    }

    @PostMapping("/coupons")
    @PreAuthorize("hasAnyRole('OWNER', 'MARKETING_MANAGER')")
    public ResponseEntity<?> saveCoupon(@RequestBody Coupon coupon) {
        Coupon saved = couponRepo.save(coupon);
        auditService.log("SAVE_COUPON", "Coupon", saved.getCode(), saved.getDiscountType());
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/coupons/{id}")
    @PreAuthorize("hasAnyRole('OWNER', 'MARKETING_MANAGER')")
    public ResponseEntity<?> deleteCoupon(@PathVariable Long id) {
        couponRepo.deleteById(id);
        auditService.log("DELETE_COUPON", "Coupon", String.valueOf(id), "Deleted coupon");
        return ResponseEntity.ok(Map.of("message", "Coupon deleted."));
    }

    @PatchMapping("/coupons/{id}/display")
    @PreAuthorize("hasAnyRole('OWNER', 'MARKETING_MANAGER')")
    public ResponseEntity<?> toggleCouponDisplay(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> req) {
        Coupon coupon = couponRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Coupon not found."));
        boolean next = (req != null && req.containsKey("displayOnStorefront"))
                ? Boolean.parseBoolean(String.valueOf(req.get("displayOnStorefront")))
                : !coupon.isDisplayOnStorefront();
        coupon.setDisplayOnStorefront(next);
        Coupon saved = couponRepo.save(coupon);
        auditService.log("TOGGLE_COUPON_DISPLAY", "Coupon", String.valueOf(saved.getId()),
                saved.getCode() + " display=" + saved.isDisplayOnStorefront());
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/sale-events")
    @PreAuthorize("hasAnyRole('OWNER', 'MARKETING_MANAGER')")
    public ResponseEntity<?> saveSaleEvent(@RequestBody SaleEvent event) {
        return ResponseEntity.ok(saleEventRepo.save(event));
    }

    @GetMapping("/cms")
    @PreAuthorize("hasAnyRole('OWNER', 'MARKETING_MANAGER')")
    public ResponseEntity<?> listCms() {
        return ResponseEntity.ok(bannerRepo.findAll().stream()
                .sorted(Comparator.comparing(BannerPage::getId, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList());
    }

    @PostMapping("/cms")
    @PreAuthorize("hasAnyRole('OWNER', 'MARKETING_MANAGER')")
    public ResponseEntity<?> saveCms(@RequestBody BannerPage page) {
        if (page.isImageOnly() && (page.getTitle() == null || page.getTitle().isBlank())) {
            page.setTitle("Image Hero Slide");
        }
        if (page.isImageOnly()) {
            page.setBadgeText(null);
            page.setContent("");
        }
        if (page.getStatus() == null || page.getStatus().isBlank()) {
            page.setStatus("PUBLISHED");
        }
        if (page.getThemeColor() == null || page.getThemeColor().isBlank()) {
            page.setThemeColor("#5e1322");
        }
        page.setBadgeText(page.getBadgeText() != null && !page.getBadgeText().isBlank()
                ? page.getBadgeText().trim()
                : null);
        page.setImageUrl(page.getImageUrl() != null && !page.getImageUrl().isBlank()
                ? page.getImageUrl().trim()
                : null);
        if (page.getId() == null) {
            if (page.getSlug() == null || page.getSlug().isBlank() || bannerRepo.existsBySlug(page.getSlug())) {
                String base = (page.getSlug() != null && !page.getSlug().isBlank())
                        ? page.getSlug()
                        : "cms-item";
                page.setSlug(base + "-" + System.currentTimeMillis());
            }
            if (page.getSortOrder() <= 0) {
                int maxOrder = bannerRepo.findByPlacementOrderBySortOrderAscIdAsc(page.getPlacement())
                        .stream()
                        .mapToInt(BannerPage::getSortOrder)
                        .max()
                        .orElse(0);
                page.setSortOrder(maxOrder + 1);
            }
        }
        BannerPage saved = bannerRepo.save(page);
        auditService.log("SAVE_CMS", "BannerPage", String.valueOf(saved.getId()), saved.getTitle());
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/cms/{id}")
    @PreAuthorize("hasAnyRole('OWNER', 'MARKETING_MANAGER')")
    public ResponseEntity<?> deleteCms(@PathVariable Long id) {
        bannerRepo.deleteById(id);
        auditService.log("DELETE_CMS", "BannerPage", String.valueOf(id), "Deleted CMS item");
        return ResponseEntity.ok(Map.of("message", "CMS item deleted."));
    }

    @PatchMapping("/reviews/{id}/moderate")
    @PreAuthorize("hasAnyRole('OWNER', 'MARKETING_MANAGER')")
    public ResponseEntity<?> moderateReview(@PathVariable Long id, @RequestBody Map<String, String> req) {
        return ResponseEntity.ok(reviewService.moderateReview(id, req.get("status")));
    }

    @GetMapping("/inventory")
    @PreAuthorize("hasAnyRole('OWNER', 'CATALOGUE_MANAGER')")
    public ResponseEntity<?> listInventory() {
        return ResponseEntity.ok(variantRepo.findAll().stream()
                .sorted(Comparator.comparing(Variant::getId, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList());
    }

    // --- Shipping Rules & Pincodes (OWNER, ORDER_STAFF) ---
    @GetMapping("/shipping/pincodes")
    @PreAuthorize("hasAnyRole('OWNER', 'ORDER_STAFF')")
    public ResponseEntity<?> listPincodes() {
        return ResponseEntity.ok(pincodeRepo.findAll().stream()
                .sorted(Comparator.comparing(ServiceablePincode::getPincode, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList());
    }

    @GetMapping("/shipping/rules")
    @PreAuthorize("hasAnyRole('OWNER', 'ORDER_STAFF')")
    public ResponseEntity<?> listShippingRules() {
        return ResponseEntity.ok(shippingRuleRepo.findAll().stream()
                .sorted(Comparator.comparing(ShippingRule::getId, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList());
    }

    @PostMapping("/shipping/pincodes")
    @PreAuthorize("hasAnyRole('OWNER', 'ORDER_STAFF')")
    public ResponseEntity<?> savePincode(@RequestBody ServiceablePincode sp) {
        return ResponseEntity.ok(pincodeRepo.save(sp));
    }

    @PostMapping("/shipping/rules")
    @PreAuthorize("hasAnyRole('OWNER', 'ORDER_STAFF')")
    public ResponseEntity<?> saveShippingRule(@RequestBody ShippingRule rule) {
        return ResponseEntity.ok(shippingRuleRepo.save(rule));
    }

    // --- Support Tickets (OWNER, ORDER_STAFF) ---
    @GetMapping("/support/tickets")
    @PreAuthorize("hasAnyRole('OWNER', 'ORDER_STAFF')")
    public ResponseEntity<?> listSupportTickets() {
        return ResponseEntity.ok(supportTicketRepo.findAll().stream()
                .sorted(Comparator.comparing(SupportTicket::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(SupportTicket::getId, Comparator.nullsLast(Comparator.naturalOrder()))
                        .reversed())
                .toList());
    }

    @PatchMapping("/support/tickets/{id}")
    @PreAuthorize("hasAnyRole('OWNER', 'ORDER_STAFF')")
    public ResponseEntity<?> replySupportTicket(@PathVariable Long id, @RequestBody Map<String, String> req) {
        SupportTicket t = supportTicketRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Support ticket not found."));
        if (req.get("status") != null) t.setStatus(req.get("status"));
        if (req.get("adminReply") != null) t.setAdminReply(req.get("adminReply"));
        SupportTicket saved = supportTicketRepo.save(t);
        auditService.log("UPDATE_SUPPORT_TICKET", "SupportTicket", saved.getTicketNumber(), saved.getStatus());
        return ResponseEntity.ok(saved);
    }

    // --- Reports & Audit Logs (OWNER) ---
    private void validateReportDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please select both From and To dates before generating a report.");
        }
        if (from.isAfter(to)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "From date cannot be after To date.");
        }
    }

    @GetMapping("/reports/{type}")
    public ResponseEntity<?> report(
            @PathVariable String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        validateReportDateRange(from, to);
        return ResponseEntity.ok(dashboardService.generateReport(type, from, to));
    }

    @GetMapping("/reports/sales/export")
    public ResponseEntity<String> exportSalesCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        validateReportDateRange(from, to);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ahaan-collection-sales-report.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(dashboardService.exportSalesCsv(from, to));
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<?> auditLogs() {
        return ResponseEntity.ok(auditLogRepo.findTop100ByOrderByCreatedAtDesc().stream().map(log -> {
            User actor = log.getAdminId() != null ? userRepo.findById(log.getAdminId()).orElse(null) : null;
            return Map.of(
                    "id", log.getId(),
                    "actorName", actor != null ? actor.getName() : "System",
                    "actorEmail", log.getAdminEmail() != null ? log.getAdminEmail() : (actor != null && actor.getEmail() != null ? actor.getEmail() : "system"),
                    "actorRole", actor != null ? actor.getRole().name() : "SYSTEM",
                    "action", log.getAction(),
                    "entityType", log.getEntityType(),
                    "entityId", log.getEntityId() != null ? log.getEntityId() : "",
                    "details", log.getDetails() != null ? log.getDetails() : "",
                    "createdAt", log.getCreatedAt()
            );
        }).toList());
    }

    // --- Staff User Management (OWNER only) ---
    private Map<String, Object> toStaffDto(User u) {
        return Map.of(
                "id", u.getId(),
                "name", u.getName(),
                "email", u.getEmail() != null ? u.getEmail() : "",
                "phone", u.getPhone() != null ? u.getPhone() : "",
                "role", u.getRole().name(),
                "status", u.getStatus(),
                "createdAt", u.getCreatedAt()
        );
    }

    private Role parseStaffRole(String raw) {
        try {
            Role role = Role.valueOf(raw == null ? "" : raw.trim().toUpperCase());
            if (!ASSIGNABLE_STAFF_ROLES.contains(role)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Only a single Owner account is permitted. Assign Catalogue Manager, Order Staff, or Marketing Manager instead.");
            }
            return role;
        } catch (IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid staff role: " + raw);
        }
    }

    @GetMapping("/staff")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<List<Map<String, Object>>> listStaffUsers() {
        List<Map<String, Object>> staff = userRepo.findAll().stream()
                .filter(u -> STAFF_ROLES.contains(u.getRole()) && !"DELETED".equals(u.getStatus()))
                .map(this::toStaffDto)
                .toList();
        return ResponseEntity.ok(staff);
    }

    @PostMapping("/staff")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<?> createStaffUser(@RequestBody Map<String, String> req) {
        String name = req.get("name") == null ? "" : req.get("name").trim();
        String email = req.get("email") == null ? "" : req.get("email").trim().toLowerCase();
        String phone = req.get("phone") == null ? "" : req.get("phone").trim();
        String password = req.get("password") == null ? "" : req.get("password");
        Role role = parseStaffRole(req.get("role"));
        String status = req.get("status") != null && !req.get("status").isBlank()
                ? req.get("status").trim().toUpperCase() : "ACTIVE";

        if (name.isBlank() || email.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Name and email are required.");
        }
        if (password.length() < 6) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password must be at least 6 characters.");
        }
        if (!phone.isBlank() && !phone.matches("^[0-9]{10}$")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mobile number must be exactly 10 digits.");
        }
        if (userRepo.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        if (!phone.isBlank() && userRepo.existsByPhone(phone)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this mobile number already exists.");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone.isBlank() ? null : phone);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        user.setStatus(status);
        user.setEmailVerified(true);
        user.setPhoneVerified(!phone.isBlank());
        User saved = userRepo.save(user);

        auditService.log("CREATE_STAFF_USER", "User", String.valueOf(saved.getId()),
                saved.getEmail() + " (" + saved.getRole().name() + ")");
        return ResponseEntity.status(HttpStatus.CREATED).body(toStaffDto(saved));
    }

    @PutMapping("/staff/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<?> updateStaffUser(@PathVariable Long id, @RequestBody Map<String, String> req) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Staff user not found."));
        if (!STAFF_ROLES.contains(user.getRole())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only staff accounts can be managed here.");
        }
        if (user.getRole() == Role.OWNER) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only a single Owner account is permitted and cannot be modified here.");
        }

        if (req.get("name") != null && !req.get("name").isBlank()) {
            user.setName(req.get("name").trim());
        }
        if (req.get("email") != null && !req.get("email").isBlank()) {
            String nextEmail = req.get("email").trim().toLowerCase();
            if (!nextEmail.equals(user.getEmail()) && userRepo.existsByEmail(nextEmail)) {
                throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists.");
            }
            user.setEmail(nextEmail);
        }
        if (req.get("phone") != null) {
            String nextPhone = req.get("phone").trim();
            if (!nextPhone.isBlank() && !nextPhone.matches("^[0-9]{10}$")) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Mobile number must be exactly 10 digits.");
            }
            if (!nextPhone.isBlank() && !nextPhone.equals(user.getPhone()) && userRepo.existsByPhone(nextPhone)) {
                throw new ApiException(HttpStatus.CONFLICT, "An account with this mobile number already exists.");
            }
            user.setPhone(nextPhone.isBlank() ? null : nextPhone);
            user.setPhoneVerified(!nextPhone.isBlank());
        }
        if (req.get("role") != null && !req.get("role").isBlank()) {
            user.setRole(parseStaffRole(req.get("role")));
        }
        if (req.get("status") != null && !req.get("status").isBlank()) {
            user.setStatus(req.get("status").trim().toUpperCase());
        }
        if (req.get("password") != null && !req.get("password").isBlank()) {
            if (req.get("password").length() < 6) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Password must be at least 6 characters.");
            }
            user.setPasswordHash(passwordEncoder.encode(req.get("password")));
        }

        User saved = userRepo.save(user);
        auditService.log("UPDATE_STAFF_USER", "User", String.valueOf(saved.getId()),
                saved.getEmail() + " -> " + saved.getRole().name() + " (" + saved.getStatus() + ")");
        return ResponseEntity.ok(toStaffDto(saved));
    }

    @DeleteMapping("/staff/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<?> deleteStaffUser(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        if (principal != null && id.equals(principal.getId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot delete your own active Owner account.");
        }
        User user = userRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Staff user not found."));
        if (!STAFF_ROLES.contains(user.getRole())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only staff accounts can be deleted here.");
        }
        String email = user.getEmail();
        userRepo.delete(user);
        auditService.log("DELETE_STAFF_USER", "User", String.valueOf(id), "Deleted staff user " + email);
        return ResponseEntity.ok(Map.of("message", "Staff user deleted."));
    }
}
