
package com.reeldev.booking_ticket.client;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SeatInventoryClient {

    private final RestClient restClient;

    public SeatInventoryClient(
            @Value("${seat.inventory.url:http://localhost:8084}")
            String seatInventoryUrl) {

        this.restClient = RestClient.create(seatInventoryUrl);
    }

    public void lockSeats(
            Long showtimeId,
            Long userId,
            String bookingRef,
            List<String> seatNumbers) {

        Map<String, Object> request = Map.of(
                "showtimeId", showtimeId,
                "userId", userId,
                "bookingRef", bookingRef,
                "seatNumbers", seatNumbers
        );

        restClient.post()
                .uri("/api/seats/lock")
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    public void releaseSeats(String bookingRef) {

        restClient.post()
                .uri("/api/seats/release/{bookingRef}", bookingRef)
                .retrieve()
                .toBodilessEntity();
    }
}
