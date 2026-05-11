package com.sentiment.controller;

import com.sentiment.dto.ReviewCreateRequest;
import com.sentiment.dto.ReviewResponse;
import com.sentiment.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@Valid @RequestBody ReviewCreateRequest request) {
        return reviewService.create(request);
    }

    @GetMapping
    public List<ReviewResponse> findAll(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String sentiment) {
        return reviewService.findAll(productId, sentiment);
    }

    @GetMapping("/{id}")
    public ReviewResponse findById(@PathVariable Long id) {
        return reviewService.findById(id);
    }
}
