package com.ahaancollection.controller;

import com.ahaancollection.entity.Product;
import com.ahaancollection.security.UserPrincipal;
import com.ahaancollection.service.CatalogService;
import com.ahaancollection.service.InventoryService;
import com.ahaancollection.service.PromotionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    private final CatalogService catalogService;
    private final InventoryService inventoryService;
    private final PromotionService promotionService;

    public CatalogController(CatalogService catalogService, InventoryService inventoryService, PromotionService promotionService) {
        this.catalogService = catalogService;
        this.inventoryService = inventoryService;
        this.promotionService = promotionService;
    }

    @GetMapping("/categories")
    public ResponseEntity<?> categories() {
        return ResponseEntity.ok(catalogService.getAllActiveCategories());
    }

    @GetMapping("/collections")
    public ResponseEntity<?> collections() {
        return ResponseEntity.ok(catalogService.getAllCollections());
    }

    @GetMapping("/sale-events")
    public ResponseEntity<?> saleEvents() {
        return ResponseEntity.ok(promotionService.getActiveSaleEvents());
    }

    @GetMapping("/products")
    public ResponseEntity<?> products(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String collection,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String fabric,
            @RequestParam(required = false) String colour,
            @RequestParam(required = false) String size,
            @RequestParam(required = false) String occasion,
            @RequestParam(required = false) String pattern,
            @RequestParam(required = false) String workType,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean inStockOnly,
            @RequestParam(defaultValue = "popularity") String sortBy,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int pageSize
    ) {
        return ResponseEntity.ok(catalogService.filterProducts(
                category, collection, type, fabric, colour, size, occasion,
                pattern, workType, brand, minPrice, maxPrice, inStockOnly, sortBy, page, pageSize));
    }

    @GetMapping("/products/{slug}")
    public ResponseEntity<?> productDetail(
            @PathVariable String slug,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        Product p = catalogService.getProductBySlug(slug);
        catalogService.recordRecentlyViewed(principal != null ? principal.getId() : null, sessionId, p.getId());
        return ResponseEntity.ok(Map.of(
                "product", p,
                "related", catalogService.getRelatedProducts(p)
        ));
    }

    @GetMapping("/recently-viewed")
    public ResponseEntity<?> recentlyViewed(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        return ResponseEntity.ok(catalogService.getRecentlyViewed(
                principal != null ? principal.getId() : null, sessionId));
    }

    @PostMapping("/variants/{variantId}/notify-me")
    public ResponseEntity<?> notifyMe(
            @PathVariable Long variantId,
            @RequestBody Map<String, String> req,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        inventoryService.subscribeBackInStock(variantId, req.get("email"), principal != null ? principal.getId() : null);
        return ResponseEntity.ok(Map.of("message", "We will notify you as soon as this variant is back in stock."));
    }
}
