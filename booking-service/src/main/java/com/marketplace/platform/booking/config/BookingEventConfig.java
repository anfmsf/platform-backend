package com.marketplace.platform.booking.config;

import com.marketplace.platform.booking.application.BookingApplicationService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookingEventConfig {

    private static final Logger log = LogManager.getLogger(BookingEventConfig.class);
    private final KafkaTemplate<String, String> kafkaTemplate;

    public static final String TOPIC_BOOKING_EVENTS = "booking-events";

    @EventListener
    public void onBookingCreated(BookingApplicationService.BookingCreatedEvent event) {
        String payload = "{\"bookingId\":\"" + event.bookingId() + "\",\"customerId\":\"" + event.customerId() + "\",\"status\":\"" + event.status() + "\"}";
        kafkaTemplate.send(TOPIC_BOOKING_EVENTS, event.bookingId().toString(), payload);
        log.info("Published BookingCreated to Kafka: {}", event.bookingId());
    }
}
