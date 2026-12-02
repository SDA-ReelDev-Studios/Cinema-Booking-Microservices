
package com.reeldev.notification_service.event;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.reeldev.notification_service.model.Notification;
import com.reeldev.notification_service.repository.NotificationRepository;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventListener {

    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public NotificationEventListener(
            NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // 1. Payment Successful Notification
    @KafkaListener(topics = "payment-succeeded")
    public void handlePaymentSuccessful(String message) {

        System.out.println("Received payment-succeeded event: " + message);

        try {
            JsonNode event = objectMapper.readTree(message);
            Long userId = getUserId(event);

            if (userId == null) {
                System.out.println(
                        "Payment event has no userId. Notification skipped.");
                return;
            }

            String bookingRef = event.path("bookingRef").asText();

            Notification notification = new Notification(
                    userId,
                    "Payment Successful",
                    "Your payment for booking "
                            + bookingRef + " was successful.",
                    "PAYMENT_SUCCESSFUL"
            );

            notificationRepository.save(notification);

            System.out.println("Payment notification created.");

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to process payment-succeeded event", e);
        }
    }

    // 2. Booking Confirmed Notification
    @KafkaListener(topics = "booking-confirmed")
    public void handleBookingConfirmed(String message) {

        System.out.println("Received booking-confirmed event: " + message);

        try {
            JsonNode event = objectMapper.readTree(message);
            Long userId = getUserId(event);

            if (userId == null) {
                System.out.println(
                        "Booking event has no userId. Notification skipped.");
                return;
            }

            String bookingRef = event.path("bookingRef").asText();
            String movieTitle = event.path("movieTitle").asText();

            Notification notification = new Notification(
                    userId,
                    "Booking Confirmed",
                    "Your booking for " + movieTitle
                            + " has been confirmed. Booking reference: "
                            + bookingRef,
                    "BOOKING_CONFIRMED"
            );

            notificationRepository.save(notification);

            System.out.println("Booking confirmation notification created.");

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to process booking-confirmed event", e);
        }
    }

    // 3. Booking Cancelled Notification
    @KafkaListener(topics = "booking-cancelled")
    public void handleBookingCancelled(String message) {

        System.out.println("Received booking-cancelled event: " + message);

        try {
            JsonNode event = objectMapper.readTree(message);
            Long userId = getUserId(event);

            if (userId == null) {
                System.out.println(
                        "Booking event has no userId. Notification skipped.");
                return;
            }

            String bookingRef = event.path("bookingRef").asText();
            String movieTitle = event.path("movieTitle").asText();

            Notification notification = new Notification(
                    userId,
                    "Booking Cancelled",
                    "Your booking for " + movieTitle
                            + " has been cancelled. Booking reference: "
                            + bookingRef,
                    "BOOKING_CANCELLED"
            );

            notificationRepository.save(notification);

            System.out.println("Booking cancellation notification created.");

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to process booking-cancelled event", e);
        }
    }

    private Long getUserId(JsonNode event) {
        JsonNode userIdNode = event.get("userId");

        if (userIdNode == null || userIdNode.isNull()
                || userIdNode.asText().isBlank()) {
            return null;
        }

        return userIdNode.asLong();
    }
}
