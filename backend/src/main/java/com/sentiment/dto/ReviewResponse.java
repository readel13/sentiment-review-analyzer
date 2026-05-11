package com.sentiment.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReviewResponse {
    private Long id;
    private Long productId;
    private String authorName;
    private String text;
    private LocalDateTime createdAt;
    private String sentimentLabel;
    private Double sentimentScore;
    private String rawModelLabel;
    private LocalDateTime analyzedAt;
}
