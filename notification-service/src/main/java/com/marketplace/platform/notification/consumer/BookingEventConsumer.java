package com.marketplace.platform.notification.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingEventConsumer {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "booking-events", groupId = "notification-service")
    public void consume(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String bookingId = node.has("bookingId") ? node.get("bookingId").asText() : "?";
            String status = node.has("status") ? node.get("status").asText() : "?";
            log.info("Booking event received: bookingId={}, status={}. Would send email/SMS/push here.", bookingId, status);
            // In production: resolve user contact, pick template, send via email/SMS/push client
        } catch (Exception e) {
            log.warn("Failed to process booking event: {}", e.getMessage());
        }
    }
}
