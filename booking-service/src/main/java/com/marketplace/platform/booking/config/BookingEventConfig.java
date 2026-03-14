package com.marketplace.platform.booking.config;

import com.marketplace.platform.booking.application.BookingApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingEventConfig {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public static final String TOPIC_BOOKING_EVENTS = "booking-events";

    @EventListener
    public void onBookingCreated(BookingApplicationService.BookingCreatedEvent event) {
        String payload = "{\"bookingId\":\"" + event.bookingId() + "\",\"customerId\":\"" + event.customerId() + "\",\"status\":\"" + event.status() + "\"}";
        kafkaTemplate.send(TOPIC_BOOKING_EVENTS, event.bookingId().toString(), payload);
        log.info("Published BookingCreated to Kafka: {}", event.bookingId());
    }
}
