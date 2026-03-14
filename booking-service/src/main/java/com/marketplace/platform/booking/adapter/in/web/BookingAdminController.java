package com.marketplace.platform.booking.adapter.in.web;

import com.marketplace.platform.booking.application.BookingApplicationService;
import com.marketplace.platform.common.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bookings/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class BookingAdminController {

    private final BookingApplicationService bookingService;

    @GetMapping
    public ResponseEntity<PageResponse<BookingApplicationService.BookingDto>> listAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(bookingService.listAllForAdmin(PageRequest.of(page, size)));
    }
}
