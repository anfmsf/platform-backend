package com.marketplace.platform.booking.adapter.in.web;

import com.marketplace.platform.booking.application.BookingApplicationService;
import com.marketplace.platform.common.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingApplicationService bookingService;

    @PostMapping
    public ResponseEntity<BookingApplicationService.BookingDto> create(
            @RequestHeader("X-Auth-Id") UUID authId,
            @RequestBody BookingApplicationService.CreateBookingCommand command) {
        return ResponseEntity.status(201).body(bookingService.create(authId, command));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingApplicationService.BookingDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(bookingService.getById(id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<BookingApplicationService.BookingDto>> listByCustomer(
            @RequestHeader("X-Auth-Id") UUID authId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(bookingService.listByCustomer(authId, PageRequest.of(page, size)));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<BookingApplicationService.BookingDto> cancel(
            @PathVariable UUID id,
            @RequestHeader("X-Auth-Id") UUID authId) {
        return ResponseEntity.ok(bookingService.cancel(id, authId));
    }
}
