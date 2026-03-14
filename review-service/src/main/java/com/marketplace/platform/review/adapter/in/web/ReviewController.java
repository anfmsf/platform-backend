package com.marketplace.platform.review.adapter.in.web;

import com.marketplace.platform.common.dto.PageResponse;
import com.marketplace.platform.review.application.ReviewApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewApplicationService reviewService;

    @PostMapping
    public ResponseEntity<ReviewApplicationService.ReviewDto> create(
            @RequestHeader("X-Auth-Id") UUID authId,
            @RequestBody ReviewApplicationService.CreateReviewCommand command) {
        return ResponseEntity.status(201).body(reviewService.create(authId, command));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReviewApplicationService.ReviewDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(reviewService.getById(id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ReviewApplicationService.ReviewDto>> listByProvider(
            @RequestParam UUID providerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(reviewService.listByProvider(providerId, PageRequest.of(page, size)));
    }

    @GetMapping("/providers/{providerId}/summary")
    public ResponseEntity<ReviewApplicationService.RatingSummaryDto> getProviderSummary(@PathVariable UUID providerId) {
        return ResponseEntity.ok(reviewService.getProviderSummary(providerId));
    }
}
