package com.ahaancollection.service;

import com.ahaancollection.entity.Product;
import com.ahaancollection.entity.ProductQuestion;
import com.ahaancollection.entity.Review;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.repository.OrderItemRepository;
import com.ahaancollection.repository.ProductQuestionRepository;
import com.ahaancollection.repository.ProductRepository;
import com.ahaancollection.repository.ReviewRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepo;
    private final ProductQuestionRepository questionRepo;
    private final OrderItemRepository orderItemRepo;
    private final ProductRepository productRepo;
    private final AuditService auditService;

    public ReviewService(ReviewRepository reviewRepo, ProductQuestionRepository questionRepo,
                         OrderItemRepository orderItemRepo, ProductRepository productRepo,
                         AuditService auditService) {
        this.reviewRepo = reviewRepo;
        this.questionRepo = questionRepo;
        this.orderItemRepo = orderItemRepo;
        this.productRepo = productRepo;
        this.auditService = auditService;
    }

    public List<Review> getApprovedReviews(Long productId) {
        return reviewRepo.findByProductIdAndStatusOrderByCreatedAtDesc(productId, "APPROVED");
    }

    @Transactional
    public Review addVerifiedReview(Long userId, Long productId, int rating, String title, String comment, String mediaUrlsJson) {
        if (rating < 1 || rating > 5) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Rating must be between 1 and 5.");
        }
        // FR-10.1: Verified buyer check
        if (!orderItemRepo.hasUserPurchasedProduct(userId, productId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only verified buyers who purchased this item can submit a review.");
        }
        Review r = new Review();
        r.setProductId(productId);
        r.setUserId(userId);
        r.setRating(rating);
        r.setTitle(title);
        r.setComment(comment);
        r.setMediaUrlsJson(mediaUrlsJson);
        r.setVerifiedBuyer(true);
        r.setStatus("APPROVED");
        Review saved = reviewRepo.save(r);
        recalculateProductRating(productId);
        return saved;
    }

    @Transactional
    public Review moderateReview(Long reviewId, String status) {
        Review r = reviewRepo.findById(reviewId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Review not found."));
        r.setStatus(status);
        Review saved = reviewRepo.save(r);
        recalculateProductRating(r.getProductId());
        auditService.log("MODERATE_REVIEW", "Review", String.valueOf(reviewId), "Status -> " + status);
        return saved;
    }

    public List<ProductQuestion> getQuestions(Long productId) {
        return questionRepo.findByProductIdOrderByCreatedAtDesc(productId);
    }

    @Transactional
    public ProductQuestion askQuestion(Long productId, Long userId, String askerName, String question) {
        ProductQuestion pq = new ProductQuestion();
        pq.setProductId(productId);
        pq.setUserId(userId);
        pq.setAskerName(askerName);
        pq.setQuestion(question);
        return questionRepo.save(pq);
    }

    @Transactional
    public ProductQuestion answerQuestion(Long questionId, String answer) {
        ProductQuestion pq = questionRepo.findById(questionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Question not found."));
        pq.setAnswer(answer);
        pq.setAnsweredAt(LocalDateTime.now());
        return questionRepo.save(pq);
    }

    private void recalculateProductRating(Long productId) {
        List<Review> approved = reviewRepo.findByProductIdAndStatusOrderByCreatedAtDesc(productId, "APPROVED");
        Product p = productRepo.findById(productId).orElse(null);
        if (p == null) return;
        p.setReviewCount(approved.size());
        if (approved.isEmpty()) {
            p.setAverageRating(BigDecimal.ZERO);
        } else {
            double avg = approved.stream().mapToInt(Review::getRating).average().orElse(0.0);
            p.setAverageRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        }
        productRepo.save(p);
    }
}
