package com.sentiment.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "alert")
public class AlertConfig {
    private double negativeThreshold = 0.5;
    private int minReviews = 5;
}
