package com.sentiment.service;

import com.sentiment.dto.ReviewCreateRequest;
import com.sentiment.dto.ReviewResponse;
import com.sentiment.model.Product;
import com.sentiment.model.Review;
import com.sentiment.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductService productService;
    private final MlClientService mlClientService;

    /**
     * Create a review and automatically analyze its sentiment via ML service.
     */
    public ReviewResponse create(ReviewCreateRequest request) {
        Product product = productService.getEntity(request.getProductId());

        Review review = Review.builder()
                .product(product)
                .authorName(request.getAuthorName())
                .text(request.getText())
                .build();

        // Call ML service for sentiment analysis
        Map<String, Object> prediction = mlClientService.analyzeSentiment(request.getText());
        if (prediction != null) {
            review.setSentimentLabel((String) prediction.get("label"));
            review.setSentimentScore(((Number) prediction.get("score")).doubleValue());
            review.setRawModelLabel((String) prediction.get("rawLabel"));
            review.setAnalyzedAt(LocalDateTime.now());
        } else {
            log.warn("ML service unavailable, saving review without sentiment analysis");
        }

        review = reviewRepository.save(review);
        return toResponse(review);
    }

    public List<ReviewResponse> findAll(Long productId, String sentiment) {
        List<Review> reviews;
        if (productId != null && sentiment != null) {
            reviews = reviewRepository.findByProductIdAndSentimentLabelOrderByCreatedAtDesc(productId, sentiment);
        } else if (productId != null) {
            reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
        } else if (sentiment != null) {
            reviews = reviewRepository.findBySentimentLabelOrderByCreatedAtDesc(sentiment);
        } else {
            reviews = reviewRepository.findAll();
        }
        return reviews.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ReviewResponse findById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found with id: " + id));
        return toResponse(review);
    }

    private ReviewResponse toResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setProductId(review.getProduct().getId());
        response.setAuthorName(review.getAuthorName());
        response.setText(review.getText());
        response.setCreatedAt(review.getCreatedAt());
        response.setSentimentLabel(review.getSentimentLabel());
        response.setSentimentScore(review.getSentimentScore());
        response.setRawModelLabel(review.getRawModelLabel());
        response.setAnalyzedAt(review.getAnalyzedAt());
        return response;
    }
}
