package com.sentiment.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

/**
 * HTTP client for communicating with the ML microservice.
 */
@Slf4j
@Service
public class MlClientService {

    private final WebClient webClient;
    private final String mlServiceUrl;

    public MlClientService(WebClient webClient, @Value("${ml.service.url}") String mlServiceUrl) {
        this.webClient = webClient;
        this.mlServiceUrl = mlServiceUrl;
    }

    /**
     * Send text to ML service and get sentiment prediction.
     * Returns map with keys: label, score, rawLabel
     */
    public Map<String, Object> analyzeSentiment(String text) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = webClient.post()
                    .uri(mlServiceUrl + "/predict")
                    .bodyValue(Map.of("text", text))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            return response;
        } catch (Exception e) {
            log.error("ML Service call failed: {}", e.getMessage());
            return null;
        }
    }
}
