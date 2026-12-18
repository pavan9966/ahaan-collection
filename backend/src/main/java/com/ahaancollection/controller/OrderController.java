package com.ahaancollection.controller;

import com.ahaancollection.entity.Order;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.integration.MediaStorageService;
import com.ahaancollection.repository.OrderRepository;
import com.ahaancollection.repository.ReturnRefundRepository;
import com.ahaancollection.repository.ShipmentRepository;
import com.ahaancollection.security.CustomerAccessGuard;
import com.ahaancollection.security.UserPrincipal;
import com.ahaancollection.service.InvoiceService;
import com.ahaancollection.service.OrderService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepo;
    private final ShipmentRepository shipmentRepo;
    private final ReturnRefundRepository returnRepo;
    private final OrderService orderService;
    private final InvoiceService invoiceService;
    private final MediaStorageService mediaStorageService;

    public OrderController(OrderRepository orderRepo, ShipmentRepository shipmentRepo,
                           ReturnRefundRepository returnRepo, OrderService orderService,
                           InvoiceService invoiceService, MediaStorageService mediaStorageService) {
        this.orderRepo = orderRepo;
        this.shipmentRepo = shipmentRepo;
        this.returnRepo = returnRepo;
        this.orderService = orderService;
        this.invoiceService = invoiceService;
        this.mediaStorageService = mediaStorageService;
    }

    private void populateReturnInfo(Order order) {
        orderService.populateItemReturnMetadata(order);
    }

    @GetMapping
    public ResponseEntity<?> myOrders(@AuthenticationPrincipal UserPrincipal principal) {
        CustomerAccessGuard.requireCustomer(principal);
        var orders = orderRepo.findByUserIdOrderByCreatedAtDesc(principal.getId());
        orders.forEach(this::populateReturnInfo);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/track/{orderNumber}")
    public ResponseEntity<?> trackOrder(@PathVariable String orderNumber) {
        Order order = orderRepo.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found."));
        populateReturnInfo(order);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("order", order);
        body.put("shipment", shipmentRepo.findByOrderId(order.getId()).orElse(null));
        return ResponseEntity.ok(body);
    }

    @PostMapping("/{orderNumber}/cancel")
    public ResponseEntity<?> cancel(@PathVariable String orderNumber, @AuthenticationPrincipal UserPrincipal principal) {
        CustomerAccessGuard.requireCustomer(principal);
        Order cancelled = orderService.cancelOrder(orderNumber, principal.getId(), false);
        String refundMessage = "REFUNDED".equals(cancelled.getPaymentStatus())
                ? "Order cancelled. Your refund of Rs. " + cancelled.getTotalAmount()
                        + " has been initiated to your original payment method and will reflect within 5 working days."
                : "Order cancelled. No payment was collected for this Cash on Delivery order.";
        return ResponseEntity.ok(Map.of("order", cancelled, "refundMessage", refundMessage));
    }

    @PostMapping("/returns/upload-photo")
    public ResponseEntity<?> uploadReturnPhoto(@AuthenticationPrincipal UserPrincipal principal, @RequestParam("file") MultipartFile file) {
        CustomerAccessGuard.requireCustomer(principal);
        return ResponseEntity.ok(Map.of("url", mediaStorageService.storeMedia(file, "returns")));
    }

    @PostMapping("/items/{orderItemId}/return")
    public ResponseEntity<?> requestReturn(
            @PathVariable Long orderItemId,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody Map<String, Object> req
    ) {
        CustomerAccessGuard.requireCustomer(principal);
        Integer returnQty = req.get("returnQuantity") != null
                ? Integer.valueOf(req.get("returnQuantity").toString())
                : null;
        return ResponseEntity.ok(orderService.requestReturn(
                principal.getId(),
                orderItemId,
                req.get("requestType") != null ? req.get("requestType").toString() : null,
                req.get("reason") != null ? req.get("reason").toString() : null,
                req.get("photoUrlsJson") != null ? req.get("photoUrlsJson").toString() : null,
                req.get("refundMethod") != null ? req.get("refundMethod").toString() : null,
                returnQty));
    }

    @GetMapping("/items/{orderItemId}/returns")
    public ResponseEntity<?> getItemReturns(@PathVariable Long orderItemId) {
        return ResponseEntity.ok(returnRepo.findByOrderItemId(orderItemId));
    }

    @GetMapping("/{orderNumber}/invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable String orderNumber) {
        Order order = orderRepo.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found."));
        byte[] pdf = invoiceService.generateGstInvoicePdf(order);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice-" + orderNumber + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
