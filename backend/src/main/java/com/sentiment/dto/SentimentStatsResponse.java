package com.sentiment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SentimentStatsResponse {
    private Long productId;
    private String productName;
    private int totalReviews;
    private int positiveCount;
    private int neutralCount;
    private int negativeCount;
    private double positivePct;
    private double neutralPct;
    private double negativePct;
    private boolean alert;
}
