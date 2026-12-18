package com.ahaancollection.service;

import com.ahaancollection.entity.Product;
import com.ahaancollection.entity.Wishlist;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.integration.NotificationService;
import com.ahaancollection.repository.ProductRepository;
import com.ahaancollection.repository.UserRepository;
import com.ahaancollection.repository.WishlistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;
    private final NotificationService notificationService;

    public WishlistService(WishlistRepository wishlistRepo, ProductRepository productRepo,
                           UserRepository userRepo, NotificationService notificationService) {
        this.wishlistRepo = wishlistRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
        this.notificationService = notificationService;
    }

    public List<Wishlist> getUserWishlist(Long userId) {
        return wishlistRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public Wishlist add(Long userId, Long productId) {
        return wishlistRepo.findByUserIdAndProductId(userId, productId).orElseGet(() -> {
            Product p = productRepo.findById(productId)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found."));
            Wishlist w = new Wishlist();
            w.setUserId(userId);
            w.setProduct(p);
            w.setAddedPrice(p.getBasePrice());
            return wishlistRepo.save(w);
        });
    }

    @Transactional
    public void remove(Long userId, Long productId) {
        wishlistRepo.findByUserIdAndProductId(userId, productId).ifPresent(wishlistRepo::delete);
    }

    /**
     * FR-6.2: Notify wishlisted customers when price drops.
     */
    public void notifyOnPriceDrop(Product product) {
        List<Wishlist> watchers = wishlistRepo.findByProductId(product.getId());
        for (Wishlist w : watchers) {
            if (w.isNotifyPriceDrop() && product.getBasePrice().compareTo(w.getAddedPrice()) < 0) {
                userRepo.findById(w.getUserId()).ifPresent(u -> {
                    notificationService.sendEmail(u.getId(), u.getEmail(), "WISHLIST_PRICE_DROP",
                            "Price drop on " + product.getName(),
                            product.getName() + " is now Rs. " + product.getBasePrice() + " (was Rs. " + w.getAddedPrice() + ").");
                });
                w.setAddedPrice(product.getBasePrice());
                wishlistRepo.save(w);
            }
        }
    }
}
