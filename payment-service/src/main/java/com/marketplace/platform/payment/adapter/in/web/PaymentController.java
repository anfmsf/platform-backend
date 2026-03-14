package com.marketplace.platform.payment.adapter.in.web;

import com.marketplace.platform.payment.application.PaymentApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentApplicationService paymentService;

    @PostMapping
    public ResponseEntity<PaymentApplicationService.TransactionDto> initiate(
            @RequestBody InitiatePaymentRequest request) {
        return ResponseEntity.status(201).body(
                paymentService.initiate(request.getBookingId(), request.getAmount(), request.getPaymentMethod()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentApplicationService.TransactionDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(paymentService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<PaymentApplicationService.TransactionDto>> getByBooking(
            @RequestParam UUID bookingId) {
        return ResponseEntity.ok(paymentService.getByBookingId(bookingId));
    }

    @lombok.Data
    static class InitiatePaymentRequest {
        private UUID bookingId;
        private BigDecimal amount;
        private String paymentMethod = "CARD";
    }
}
