
package com.reeldev.booking_ticket.event;

import java.util.HashMap;
import java.util.Map;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.reeldev.booking_ticket.model.Booking;

@Component
public class BookingEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public BookingEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendBookingConfirmed(Booking booking) {
        sendBookingEvent("booking-confirmed", booking);
    }

    public void sendBookingCancelled(Booking booking) {
        sendBookingEvent("booking-cancelled", booking);
    }

    private void sendBookingEvent(String topic, Booking booking) {
        try {
            Map<String, Object> event = new HashMap<>();

            event.put("userId", booking.getUserId());
            event.put("bookingRef", booking.getBookingReferences());
            event.put("bookingId", booking.getBookingId());
            event.put("movieTitle", booking.getMovieTitle());

            String message = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    topic,
                    booking.getBookingReferences(),
                    message
            ).whenComplete((result, error) -> {
                if (error != null) {
                    System.err.println(
                            "Failed to send " + topic + ": "
                                    + error.getMessage());
                } else {
                    System.out.println(
                            "Sent Kafka event to " + topic + ": " + message);
                }
            });

        } catch (JsonProcessingException e) {
            throw new RuntimeException(
                    "Failed to create booking event", e);
        }
    }
}
