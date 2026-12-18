package com.ahaancollection.service;

import com.ahaancollection.config.AppProperties;
import com.ahaancollection.entity.*;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class CartService {

    private static final BigDecimal FALL_PICO_FEE = new BigDecimal("199.00");
    private static final BigDecimal PETTICOAT_FEE = new BigDecimal("499.00");
    private static final BigDecimal STITCHING_FEE = new BigDecimal("799.00");

    private final CartRepository cartRepo;
    private final VariantRepository variantRepo;
    private final WishlistRepository wishlistRepo;
    private final PromotionService promotionService;
    private final AppProperties props;

    public CartService(CartRepository cartRepo, VariantRepository variantRepo, WishlistRepository wishlistRepo,
                       PromotionService promotionService, AppProperties props) {
        this.cartRepo = cartRepo;
        this.variantRepo = variantRepo;
        this.wishlistRepo = wishlistRepo;
        this.promotionService = promotionService;
        this.props = props;
    }

    @Transactional
    public Cart getOrCreateCart(Long userId, String sessionId) {
        if (userId != null) {
            Cart userCart = cartRepo.findByUserId(userId).orElseGet(() -> {
                Cart c = new Cart();
                c.setUserId(userId);
                return cartRepo.save(c);
            });
            // Merge guest session cart items into user cart after login/signup
            if (sessionId != null && !sessionId.isBlank()) {
                cartRepo.findBySessionId(sessionId).ifPresent(guestCart -> {
                    if (!guestCart.getId().equals(userCart.getId()) && !guestCart.getItems().isEmpty()) {
                        for (CartItem gi : guestCart.getItems()) {
                            gi.setCart(userCart);
                            userCart.getItems().add(gi);
                        }
                        if (userCart.getCouponCode() == null && guestCart.getCouponCode() != null) {
                            userCart.setCouponCode(guestCart.getCouponCode());
                        }
                        cartRepo.save(userCart);
                        guestCart.getItems().clear();
                        cartRepo.delete(guestCart);
                    }
                });
            }
            return userCart;
        }
        String sid = (sessionId == null || sessionId.isBlank()) ? UUID.randomUUID().toString() : sessionId;
        return cartRepo.findBySessionId(sid).orElseGet(() -> {
            Cart c = new Cart();
            c.setSessionId(sid);
            return cartRepo.save(c);
        });
    }

    @Transactional
    public Map<String, Object> getCartSummary(Long userId, String sessionId) {
        Cart cart = getOrCreateCart(userId, sessionId);
        List<String> notices = new ArrayList<>();

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal addonFee = BigDecimal.ZERO;
        BigDecimal gstTotal = BigDecimal.ZERO;
        List<Map<String, Object>> itemViews = new ArrayList<>();

        for (CartItem item : cart.getItems()) {
            Variant v = item.getVariant();
            Product p = v.getProduct();
            if (v.getPrice().compareTo(item.getUnitPriceSnapshot()) != 0) {
                notices.add("Price updated for " + p.getName() + " from Rs. "
                        + item.getUnitPriceSnapshot() + " to Rs. " + v.getPrice());
                item.setUnitPriceSnapshot(v.getPrice());
            }
            if (v.getAvailableStock() < item.getQuantity()) {
                notices.add("Only " + v.getAvailableStock() + " unit(s) available for " + p.getName());
            }

            BigDecimal lineBase = v.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(lineBase);

            // Tax-inclusive GST extraction (default 5% GST)
            BigDecimal rate = (p.getGstRate() != null && p.getGstRate().compareTo(BigDecimal.ZERO) > 0)
                    ? p.getGstRate() : new BigDecimal("5.00");
            BigDecimal divisor = BigDecimal.ONE.add(rate.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
            BigDecimal baseExclTax = lineBase.divide(divisor, 2, RoundingMode.HALF_UP);
            BigDecimal lineGst = lineBase.subtract(baseExclTax);
            gstTotal = gstTotal.add(lineGst);

            BigDecimal itemAddon = BigDecimal.ZERO;
            if (item.isFallPicoSelected()) itemAddon = itemAddon.add(FALL_PICO_FEE.multiply(BigDecimal.valueOf(item.getQuantity())));
            if (item.isPetticoatSelected()) itemAddon = itemAddon.add(PETTICOAT_FEE.multiply(BigDecimal.valueOf(item.getQuantity())));
            if (item.isCustomStitchingSelected()) itemAddon = itemAddon.add(STITCHING_FEE.multiply(BigDecimal.valueOf(item.getQuantity())));
            addonFee = addonFee.add(itemAddon);

            String imageUrl = p.getMedia().stream()
                    .filter(m -> "IMAGE".equalsIgnoreCase(m.getMediaType()))
                    .map(ProductMedia::getUrl)
                    .findFirst()
                    .orElse(null);

            Map<String, Object> iv = new LinkedHashMap<>();
            iv.put("id", item.getId());
            iv.put("variantId", v.getId());
            iv.put("quantity", item.getQuantity());
            iv.put("unitPrice", v.getPrice());
            iv.put("lineTotal", lineBase);
            iv.put("gstRate", rate);
            iv.put("gstAmount", lineGst);
            iv.put("availableStock", v.getAvailableStock());
            iv.put("sku", v.getSku());
            iv.put("size", v.getSize());
            iv.put("colour", v.getColour());
            iv.put("colourHex", v.getColourHex());
            iv.put("productId", p.getId());
            iv.put("productName", p.getName());
            iv.put("productSlug", p.getSlug());
            iv.put("productType", p.getProductType());
            iv.put("categoryName", p.getCategory() != null ? p.getCategory().getName() : "");
            iv.put("fabric", p.getFabric());
            iv.put("occasion", p.getOccasion());
            iv.put("workType", p.getWorkType());
            iv.put("imageUrl", imageUrl);
            iv.put("sareeLengthMeters", p.getSareeLengthMeters());
            iv.put("blousePieceIncluded", p.getBlousePieceIncluded());
            iv.put("blouseLengthMeters", p.getBlouseLengthMeters());
            iv.put("fitType", p.getFitType());
            iv.put("dressLength", p.getDressLength());
            iv.put("fallPicoSelected", item.isFallPicoSelected());
            iv.put("petticoatSelected", item.isPetticoatSelected());
            iv.put("customStitchingSelected", item.isCustomStitchingSelected());
            iv.put("stitchingNotes", item.getStitchingNotes());
            iv.put("addonTotal", itemAddon);
            iv.put("variant", v);
            itemViews.add(iv);
        }

        BigDecimal discount = BigDecimal.ZERO;
        boolean freeShippingCoupon = false;
        if (cart.getCouponCode() != null && !cart.getCouponCode().isBlank() && !cart.getItems().isEmpty()) {
            try {
                Long ownerId = userId != null ? userId : cart.getUserId();
                Coupon coupon = promotionService.validateCoupon(cart.getCouponCode(), subtotal, ownerId);
                discount = promotionService.calculateDiscount(coupon, subtotal, cart.getItems());
                freeShippingCoupon = "FREE_SHIPPING".equals(coupon.getDiscountType());
            } catch (ApiException ex) {
                notices.add("Coupon removed: " + ex.getMessage());
                cart.setCouponCode(null);
            }
        }

        BigDecimal afterDiscount = subtotal.subtract(discount).max(BigDecimal.ZERO);
        BigDecimal shipping = (cart.getItems().isEmpty() || freeShippingCoupon
                || afterDiscount.compareTo(props.getShipping().getFreeShippingThreshold()) >= 0)
                ? BigDecimal.ZERO : props.getShipping().getDefaultFee();

        BigDecimal total = afterDiscount.add(addonFee).add(shipping).max(BigDecimal.ZERO);
        cartRepo.save(cart);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("cartId", cart.getId());
        result.put("sessionId", cart.getSessionId());
        result.put("items", itemViews);
        result.put("couponCode", cart.getCouponCode());
        result.put("subtotal", subtotal);
        result.put("discount", discount);
        result.put("addonFee", addonFee);
        result.put("shipping", shipping);
        result.put("gstIncluded", gstTotal);
        result.put("total", total);
        result.put("notices", notices);
        return result;
    }

    @Transactional
    public Map<String, Object> addItem(Long userId, String sessionId, Long variantId, int qty,
                                       boolean fallPico, boolean petticoat, boolean customStitching, String notes) {
        if (qty <= 0) throw new ApiException(HttpStatus.BAD_REQUEST, "Quantity must be at least 1.");
        Variant v = variantRepo.findById(variantId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product variant not found."));
        if (v.getAvailableStock() < qty) {
            throw new ApiException(HttpStatus.CONFLICT, "Requested quantity exceeds available stock (" + v.getAvailableStock() + ").");
        }

        Cart cart = getOrCreateCart(userId, sessionId);
        Optional<CartItem> existing = cart.getItems().stream()
                .filter(i -> i.getVariant().getId().equals(variantId)
                        && i.isFallPicoSelected() == fallPico
                        && i.isPetticoatSelected() == petticoat
                        && i.isCustomStitchingSelected() == customStitching)
                .findFirst();

        if (existing.isPresent()) {
            CartItem item = existing.get();
            int newQty = item.getQuantity() + qty;
            if (v.getAvailableStock() < newQty) {
                throw new ApiException(HttpStatus.CONFLICT, "Only " + v.getAvailableStock() + " units available.");
            }
            item.setQuantity(newQty);
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setVariant(v);
            item.setQuantity(qty);
            item.setUnitPriceSnapshot(v.getPrice());
            item.setFallPicoSelected(fallPico);
            item.setPetticoatSelected(petticoat);
            item.setCustomStitchingSelected(customStitching);
            item.setStitchingNotes(notes);
            cart.getItems().add(item);
        }
        cartRepo.save(cart);
        return getCartSummary(userId, cart.getSessionId());
    }

    @Transactional
    public Map<String, Object> updateItemQuantity(Long userId, String sessionId, Long itemId, int qty) {
        Cart cart = getOrCreateCart(userId, sessionId);
        CartItem item = cart.getItems().stream().filter(i -> i.getId().equals(itemId)).findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cart item not found."));
        if (qty <= 0) {
            cart.getItems().remove(item);
        } else {
            if (item.getVariant().getAvailableStock() < qty) {
                throw new ApiException(HttpStatus.CONFLICT, "Only " + item.getVariant().getAvailableStock() + " units available.");
            }
            item.setQuantity(qty);
        }
        cartRepo.save(cart);
        return getCartSummary(userId, cart.getSessionId());
    }

    @Transactional
    public Map<String, Object> removeItem(Long userId, String sessionId, Long itemId) {
        Cart cart = getOrCreateCart(userId, sessionId);
        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        cartRepo.save(cart);
        return getCartSummary(userId, cart.getSessionId());
    }

    @Transactional
    public Map<String, Object> moveToWishlist(Long userId, Long itemId) {
        if (userId == null) throw new ApiException(HttpStatus.UNAUTHORIZED, "Please sign in to save items to your wishlist.");
        Cart cart = getOrCreateCart(userId, null);
        CartItem item = cart.getItems().stream().filter(i -> i.getId().equals(itemId)).findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cart item not found."));

        Product product = item.getVariant().getProduct();
        if (wishlistRepo.findByUserIdAndProductId(userId, product.getId()).isEmpty()) {
            Wishlist w = new Wishlist();
            w.setUserId(userId);
            w.setProduct(product);
            w.setAddedPrice(product.getBasePrice());
            wishlistRepo.save(w);
        }
        cart.getItems().remove(item);
        cartRepo.save(cart);
        return getCartSummary(userId, null);
    }

    @Transactional
    public Map<String, Object> applyCoupon(Long userId, String sessionId, String code) {
        Cart cart = getOrCreateCart(userId, sessionId);
        if (code == null || code.isBlank()) {
            cart.setCouponCode(null);
        } else {
            BigDecimal subtotal = cart.getItems().stream()
                    .map(i -> i.getVariant().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Long ownerId = userId != null ? userId : cart.getUserId();
            Coupon coupon = promotionService.validateCoupon(code, subtotal, ownerId);
            cart.setCouponCode(coupon.getCode());
        }
        cartRepo.save(cart);
        return getCartSummary(userId, cart.getSessionId());
    }
}
