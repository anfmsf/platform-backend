package com.marketplace.platform.payment.application;

import com.marketplace.platform.common.exception.ResourceNotFoundException;
import com.marketplace.platform.payment.adapter.out.persistence.TransactionRepository;
import com.marketplace.platform.payment.adapter.out.persistence.entity.TransactionEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentApplicationService {

    private final TransactionRepository transactionRepository;

    @Transactional
    public TransactionDto initiate(UUID bookingId, java.math.BigDecimal amount, String paymentMethod) {
        TransactionEntity e = TransactionEntity.builder()
                .bookingId(bookingId)
                .amount(amount)
                .currency("INR")
                .status("PENDING")
                .paymentMethod(paymentMethod)
                .gatewayRef("txn_" + UUID.randomUUID().toString().substring(0, 8))
                .build();
        e = transactionRepository.save(e);
        return toDto(e);
    }

    public TransactionDto getById(UUID id) {
        TransactionEntity e = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        return toDto(e);
    }

    public List<TransactionDto> getByBookingId(UUID bookingId) {
        return transactionRepository.findByBookingId(bookingId).stream().map(this::toDto).collect(Collectors.toList());
    }

    private TransactionDto toDto(TransactionEntity e) {
        TransactionDto dto = new TransactionDto();
        dto.setId(e.getId());
        dto.setBookingId(e.getBookingId());
        dto.setAmount(e.getAmount());
        dto.setCurrency(e.getCurrency());
        dto.setStatus(e.getStatus());
        dto.setPaymentMethod(e.getPaymentMethod());
        dto.setGatewayRef(e.getGatewayRef());
        dto.setPaidAt(e.getPaidAt());
        dto.setCreatedAt(e.getCreatedAt());
        return dto;
    }

    @lombok.Data
    public static class TransactionDto {
        private UUID id;
        private UUID bookingId;
        private java.math.BigDecimal amount;
        private String currency;
        private String status;
        private String paymentMethod;
        private String gatewayRef;
        private Instant paidAt;
        private Instant createdAt;
    }
}
