package com.ahaancollection.controller;

import com.ahaancollection.entity.BannerPage;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.repository.BannerPageRepository;
import com.ahaancollection.repository.CouponRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cms")
public class CmsController {

    private final BannerPageRepository bannerRepo;
    private final CouponRepository couponRepo;

    public CmsController(BannerPageRepository bannerRepo, CouponRepository couponRepo) {
        this.bannerRepo = bannerRepo;
        this.couponRepo = couponRepo;
    }

    @GetMapping("/home")
    public ResponseEntity<?> homeContent() {
        return ResponseEntity.ok(Map.of(
                "announcements", bannerRepo.findByPlacementAndStatusOrderBySortOrderAsc("ANNOUNCEMENT", "PUBLISHED"),
                "heroSliders", bannerRepo.findByPlacementAndStatusOrderBySortOrderAsc("HERO_SLIDER", "PUBLISHED"),
                "couponBanners", bannerRepo.findByPlacementAndStatusOrderBySortOrderAsc("COUPONS", "PUBLISHED"),
                "displayedCoupons", couponRepo.findByActiveTrueAndDisplayOnStorefrontTrueOrderByIdAsc(),
                "blogPosts", bannerRepo.findByPlacementAndStatusOrderByCreatedAtDescIdDesc("BLOG", "PUBLISHED"),
                "staticPages", bannerRepo.findByPlacementAndStatusOrderBySortOrderAsc("STATIC_PAGE", "PUBLISHED")
        ));
    }

    @GetMapping("/pages")
    public ResponseEntity<?> listPublishedPages() {
        return ResponseEntity.ok(bannerRepo.findByPlacementAndStatusOrderBySortOrderAsc("STATIC_PAGE", "PUBLISHED"));
    }

    @GetMapping("/pages/{slug}")
    public ResponseEntity<BannerPage> getPage(@PathVariable String slug) {
        return ResponseEntity.ok(bannerRepo.findBySlugAndStatus(slug, "PUBLISHED")
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Page not found: " + slug)));
    }
}
