package com.sentiment.service;

import com.sentiment.config.AlertConfig;
import com.sentiment.dto.SentimentStatsResponse;
import com.sentiment.model.Product;
import com.sentiment.repository.ProductRepository;
import com.sentiment.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final AlertConfig alertConfig;

    /**
     * Get sentiment statistics for a specific product.
     */
    public SentimentStatsResponse getStatsForProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));

        List<Object[]> counts = reviewRepository.countBySentimentForProduct(productId);
        return buildStats(product.getId(), product.getName(), counts);
    }

    /**
     * Get sentiment statistics for all products that have reviews.
     */
    public List<SentimentStatsResponse> getAllStats() {
        List<Object[]> allCounts = reviewRepository.countBySentimentGroupedByProduct();
        Map<Long, Product> productMap = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        // Group counts by product
        Map<Long, List<Object[]>> grouped = new HashMap<>();
        for (Object[] row : allCounts) {
            Long productId = (Long) row[0];
            grouped.computeIfAbsent(productId, k -> new ArrayList<>())
                    .add(new Object[]{row[1], row[2]});
        }

        List<SentimentStatsResponse> result = new ArrayList<>();
        for (Map.Entry<Long, List<Object[]>> entry : grouped.entrySet()) {
            Product product = productMap.get(entry.getKey());
            if (product != null) {
                result.add(buildStats(product.getId(), product.getName(), entry.getValue()));
            }
        }
        return result;
    }

    private SentimentStatsResponse buildStats(Long productId, String productName, List<Object[]> counts) {
        int positive = 0, neutral = 0, negative = 0;

        for (Object[] row : counts) {
            String label = (String) row[0];
            int count = ((Number) row[1]).intValue();
            switch (label) {
                case "positive" -> positive = count;
                case "neutral" -> neutral = count;
                case "negative" -> negative = count;
            }
        }

        int total = positive + neutral + negative;
        if (total == 0) {
            return SentimentStatsResponse.builder()
                    .productId(productId)
                    .productName(productName)
                    .totalReviews(0)
                    .build();
        }

        double negativePct = (double) negative / total;
        boolean alert = total >= alertConfig.getMinReviews()
                && negativePct >= alertConfig.getNegativeThreshold();

        return SentimentStatsResponse.builder()
                .productId(productId)
                .productName(productName)
                .totalReviews(total)
                .positiveCount(positive)
                .neutralCount(neutral)
                .negativeCount(negative)
                .positivePct(Math.round((double) positive / total * 10000.0) / 10000.0)
                .neutralPct(Math.round((double) neutral / total * 10000.0) / 10000.0)
                .negativePct(Math.round(negativePct * 10000.0) / 10000.0)
                .alert(alert)
                .build();
    }
}
