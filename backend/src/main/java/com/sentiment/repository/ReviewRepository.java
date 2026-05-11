package com.sentiment.repository;

import com.sentiment.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByProductIdOrderByCreatedAtDesc(Long productId);

    List<Review> findByProductIdAndSentimentLabelOrderByCreatedAtDesc(Long productId, String sentimentLabel);

    List<Review> findBySentimentLabelOrderByCreatedAtDesc(String sentimentLabel);

    @Query("SELECT r.sentimentLabel, COUNT(r) FROM Review r WHERE r.product.id = :productId AND r.sentimentLabel IS NOT NULL GROUP BY r.sentimentLabel")
    List<Object[]> countBySentimentForProduct(@Param("productId") Long productId);

    @Query("SELECT r.product.id, r.sentimentLabel, COUNT(r) FROM Review r WHERE r.sentimentLabel IS NOT NULL GROUP BY r.product.id, r.sentimentLabel")
    List<Object[]> countBySentimentGroupedByProduct();
}
