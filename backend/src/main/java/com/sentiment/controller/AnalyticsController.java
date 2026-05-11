package com.sentiment.controller;

import com.sentiment.dto.SentimentStatsResponse;
import com.sentiment.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/sentiment")
    public List<SentimentStatsResponse> getAllStats() {
        return analyticsService.getAllStats();
    }

    @GetMapping("/sentiment/{productId}")
    public SentimentStatsResponse getProductStats(@PathVariable Long productId) {
        return analyticsService.getStatsForProduct(productId);
    }
}
