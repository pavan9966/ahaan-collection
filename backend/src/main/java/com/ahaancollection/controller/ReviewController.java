package com.ahaancollection.controller;

import com.ahaancollection.integration.MediaStorageService;
import com.ahaancollection.security.UserPrincipal;
import com.ahaancollection.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final MediaStorageService mediaStorageService;

    public ReviewController(ReviewService reviewService, MediaStorageService mediaStorageService) {
        this.reviewService = reviewService;
        this.mediaStorageService = mediaStorageService;
    }

    @PostMapping("/upload-photo")
    public ResponseEntity<?> uploadReviewPhoto(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(Map.of("url", mediaStorageService.storeMedia(file, "reviews")));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<?> getProductReviews(@PathVariable Long productId) {
        return ResponseEntity.ok(Map.of(
                "reviews", reviewService.getApprovedReviews(productId),
                "questions", reviewService.getQuestions(productId)
        ));
    }

    @PostMapping("/product/{productId}")
    public ResponseEntity<?> addReview(
            @PathVariable Long productId,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody Map<String, Object> req
    ) {
        return ResponseEntity.ok(reviewService.addVerifiedReview(
                principal.getId(),
                productId,
                Integer.parseInt(req.get("rating").toString()),
                (String) req.get("title"),
                (String) req.get("comment"),
                (String) req.get("mediaUrlsJson")
        ));
    }

    @PostMapping("/product/{productId}/questions")
    public ResponseEntity<?> askQuestion(
            @PathVariable Long productId,
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody Map<String, String> req
    ) {
        return ResponseEntity.ok(reviewService.askQuestion(
                productId,
                principal != null ? principal.getId() : null,
                req.getOrDefault("askerName", principal != null ? principal.getName() : "Guest"),
                req.get("question")
        ));
    }
}
