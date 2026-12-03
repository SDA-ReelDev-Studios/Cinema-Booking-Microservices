package com.reeldev.booking_ticket.event;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reeldev.booking_ticket.service.BookingService;

@Component
public class PaymentEventListener {

    private final BookingService bookingService;
    private final ObjectMapper objectMapper;

    public PaymentEventListener(
            BookingService bookingService,
            ObjectMapper objectMapper) {
        this.bookingService = bookingService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "payment-succeeded", groupId = "booking-service-group")
    public void handlePaymentSucceeded(String message) {

        System.out.println("Received payment-succeeded event: " + message);

        try {
            JsonNode event = objectMapper.readTree(message);
            String bookingRef = event.path("bookingRef").asText();

            if (bookingRef.isBlank()) {
                System.out.println("payment-succeeded event has no bookingRef. Skipped.");
                return;
            }

            bookingService.confirmPaidBooking(bookingRef);

        } catch (Exception e) {
            // Do not rethrow: a failing event would otherwise be retried forever
            System.err.println("Failed to confirm booking from payment event: "
                    + e.getMessage());
        }
    }
}
