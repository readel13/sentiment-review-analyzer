package com.sentiment.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private String category;
    private LocalDateTime createdAt;
}
