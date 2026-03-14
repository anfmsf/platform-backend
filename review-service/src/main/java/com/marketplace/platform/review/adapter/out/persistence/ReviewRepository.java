package com.marketplace.platform.review.adapter.out.persistence;

import com.marketplace.platform.review.adapter.out.persistence.entity.ReviewEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<ReviewEntity, UUID> {

    Optional<ReviewEntity> findByBookingId(UUID bookingId);
    Page<ReviewEntity> findByProviderId(UUID providerId, Pageable pageable);

    @Query("SELECT AVG(r.rating) FROM ReviewEntity r WHERE r.providerId = :providerId")
    Double getAverageRatingByProviderId(UUID providerId);
}
