package com.marketplace.platform.booking.application;

import com.marketplace.platform.booking.adapter.out.persistence.BookingRepository;
import com.marketplace.platform.booking.adapter.out.persistence.entity.BookingEntity;
import com.marketplace.platform.booking.client.CatalogClient;
import com.marketplace.platform.common.exception.ResourceNotFoundException;
import com.marketplace.platform.common.dto.PageResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingApplicationService {

    private static final Logger log = LogManager.getLogger(BookingApplicationService.class);
    private final BookingRepository bookingRepository;
    private final CatalogClient catalogClient;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public BookingDto create(UUID customerId, CreateBookingCommand command) {
        CatalogClient.ServiceDto svc = catalogClient.getService(command.getServiceId());
        BookingEntity e = BookingEntity.builder()
                .customerId(customerId)
                .serviceId(command.getServiceId())
                .addressId(command.getAddressId())
                .scheduledAt(command.getScheduledAt())
                .status("REQUESTED")
                .totalAmount(svc.basePrice())
                .currency(svc.currency() != null ? svc.currency() : "INR")
                .build();
        e = bookingRepository.save(e);
        log.info("Booking created id={} customerId={} serviceId={}", e.getId(), e.getCustomerId(), e.getServiceId());
        eventPublisher.publishEvent(new BookingCreatedEvent(e.getId(), e.getCustomerId(), e.getStatus()));
        return toDto(e);
    }

    public BookingDto getById(UUID id) {
        BookingEntity e = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        return toDto(e);
    }

    public PageResponse<BookingDto> listByCustomer(UUID customerId, Pageable pageable) {
        Page<BookingEntity> page = bookingRepository.findByCustomerId(customerId, pageable);
        return toPageResponse(page);
    }

    public PageResponse<BookingDto> listAllForAdmin(Pageable pageable) {
        Page<BookingEntity> page = bookingRepository.findAll(pageable);
        return toPageResponse(page);
    }

    @Transactional
    public BookingDto cancel(UUID id, UUID requesterId) {
        BookingEntity e = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (!e.getCustomerId().equals(requesterId)) {
            throw new com.marketplace.platform.common.exception.ApiException(403, "Not allowed to cancel this booking");
        }
        if ("CANCELLED".equals(e.getStatus()) || "COMPLETED".equals(e.getStatus())) {
            throw new com.marketplace.platform.common.exception.ApiException(400, "Booking cannot be cancelled");
        }
        e.setStatus("CANCELLED");
        e = bookingRepository.save(e);
        return toDto(e);
    }

    private BookingDto toDto(BookingEntity e) {
        BookingDto dto = new BookingDto();
        dto.setId(e.getId());
        dto.setCustomerId(e.getCustomerId());
        dto.setProviderId(e.getProviderId());
        dto.setServiceId(e.getServiceId());
        dto.setAddressId(e.getAddressId());
        dto.setStatus(e.getStatus());
        dto.setScheduledAt(e.getScheduledAt());
        dto.setCompletedAt(e.getCompletedAt());
        dto.setTotalAmount(e.getTotalAmount());
        dto.setCurrency(e.getCurrency());
        dto.setCreatedAt(e.getCreatedAt());
        return dto;
    }

    private PageResponse<BookingDto> toPageResponse(Page<BookingEntity> page) {
        List<BookingDto> content = page.getContent().stream().map(this::toDto).collect(Collectors.toList());
        return PageResponse.<BookingDto>builder()
                .content(content)
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .size(page.getSize())
                .number(page.getNumber())
                .build();
    }

    @lombok.Data
    public static class BookingDto {
        private UUID id;
        private UUID customerId;
        private UUID providerId;
        private UUID serviceId;
        private UUID addressId;
        private String status;
        private java.time.Instant scheduledAt;
        private java.time.Instant completedAt;
        private java.math.BigDecimal totalAmount;
        private String currency;
        private java.time.Instant createdAt;
    }

    @lombok.Data
    public static class CreateBookingCommand {
        private UUID serviceId;
        private UUID addressId;
        private java.time.Instant scheduledAt;
        private String notes;
    }

    public record BookingCreatedEvent(UUID bookingId, UUID customerId, String status) {}
}
