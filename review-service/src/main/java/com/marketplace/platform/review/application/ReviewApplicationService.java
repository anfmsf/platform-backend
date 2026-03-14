package com.marketplace.platform.review.application;

import com.marketplace.platform.common.exception.ApiException;
import com.marketplace.platform.common.exception.ResourceNotFoundException;
import com.marketplace.platform.common.dto.PageResponse;
import com.marketplace.platform.review.adapter.out.persistence.ReviewRepository;
import com.marketplace.platform.review.adapter.out.persistence.entity.ReviewEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewApplicationService {

    private final ReviewRepository reviewRepository;

    @Transactional
    public ReviewDto create(UUID customerId, CreateReviewCommand command) {
        if (reviewRepository.findByBookingId(command.getBookingId()).isPresent()) {
            throw new ApiException(409, "Review already submitted for this booking");
        }
        ReviewEntity e = ReviewEntity.builder()
                .bookingId(command.getBookingId())
                .providerId(command.getProviderId())
                .customerId(customerId)
                .rating(command.getRating())
                .comment(command.getComment())
                .build();
        e = reviewRepository.save(e);
        return toDto(e);
    }

    public ReviewDto getById(UUID id) {
        ReviewEntity e = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        return toDto(e);
    }

    public PageResponse<ReviewDto> listByProvider(UUID providerId, Pageable pageable) {
        Page<ReviewEntity> page = reviewRepository.findByProviderId(providerId, pageable);
        List<ReviewDto> content = page.getContent().stream().map(this::toDto).collect(Collectors.toList());
        return PageResponse.<ReviewDto>builder()
                .content(content)
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .size(page.getSize())
                .number(page.getNumber())
                .build();
    }

    public RatingSummaryDto getProviderSummary(UUID providerId) {
        Double avg = reviewRepository.getAverageRatingByProviderId(providerId);
        long count = reviewRepository.findByProviderId(providerId, Pageable.unpaged()).getTotalElements();
        return new RatingSummaryDto(providerId, avg != null ? avg : 0.0, count);
    }

    private ReviewDto toDto(ReviewEntity e) {
        ReviewDto dto = new ReviewDto();
        dto.setId(e.getId());
        dto.setBookingId(e.getBookingId());
        dto.setProviderId(e.getProviderId());
        dto.setCustomerId(e.getCustomerId());
        dto.setRating(e.getRating());
        dto.setComment(e.getComment());
        dto.setCreatedAt(e.getCreatedAt());
        return dto;
    }

    @lombok.Data
    public static class ReviewDto {
        private UUID id;
        private UUID bookingId;
        private UUID providerId;
        private UUID customerId;
        private Integer rating;
        private String comment;
        private java.time.Instant createdAt;
    }

    @lombok.Data
    public static class CreateReviewCommand {
        private UUID bookingId;
        private UUID providerId;
        private Integer rating;
        private String comment;
    }

    public record RatingSummaryDto(UUID providerId, double avgRating, long totalReviews) {}
}
