package com.sentiment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewCreateRequest {
    @NotNull(message = "Product ID is required")
    private Long productId;

    private String authorName;

    @NotBlank(message = "Review text is required")
    private String text;
}
