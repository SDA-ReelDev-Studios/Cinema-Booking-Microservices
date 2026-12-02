package com.reeldev.seat_inventory.kafka;

import com.reeldev.seat_inventory.dto.PaymentEvent;
import com.reeldev.seat_inventory.service.SeatService;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class SeatKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(SeatKafkaConsumer.class);

    private final SeatService seatService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SeatKafkaConsumer(SeatService seatService) {
        this.seatService = seatService;
    }

    @KafkaListener(
        id = "payment-succeeded-listener",
        topics = "payment-succeeded", 
        groupId = "seat-inventory-group", 
        autoStartup = "${kafka.listener.auto-startup:true}")

    public void handlePaymentSucceeded(String message) {
        try {
            log.info("Received payment-succeeded message: {}", message);

            PaymentEvent event = objectMapper.readValue(message, PaymentEvent.class);

            log.info("Parsed bookingRef: {}", event.getBookingRef());

            seatService.confirmBookingSeats(event.getBookingRef());

        } catch (Exception e) {
            log.error("Failed to process payment-succeeded message: {}", message, e);
        }
    }

    @KafkaListener(
        id = "payment-failed-listener",
        topics = "payment-failed", 
        groupId = "seat-inventory-group", 
        autoStartup = "${kafka.listener.auto-startup:true}")

    public void handlePaymentFailed(String message) {
        try {
            PaymentEvent event = objectMapper.readValue(message, PaymentEvent.class);
            seatService.releaseSeats(event.getBookingRef());
        } catch (Exception e) {
            log.error("Failed to process payment-failed message: {}", message, e);
        }
    }
}