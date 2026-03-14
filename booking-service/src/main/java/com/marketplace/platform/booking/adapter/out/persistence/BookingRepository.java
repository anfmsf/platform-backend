package com.marketplace.platform.booking.adapter.out.persistence;

import com.marketplace.platform.booking.adapter.out.persistence.entity.BookingEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BookingRepository extends JpaRepository<BookingEntity, UUID> {

    Page<BookingEntity> findByCustomerId(UUID customerId, Pageable pageable);
    Page<BookingEntity> findByProviderId(UUID providerId, Pageable pageable);
}
