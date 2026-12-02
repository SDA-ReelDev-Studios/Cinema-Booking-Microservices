
package com.reeldev.booking_ticket.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import org.springframework.beans.factory.annotation.Value;

@RestController
@RequestMapping("/api/seats")
@CrossOrigin(origins = {"http://localhost:5500", "http://127.0.0.1:5500"})
public class SeatController {

    private final RestClient restClient;

    public SeatController(
            @Value("${seat.inventory.url:http://localhost:8084}")
            String seatInventoryUrl) {

        this.restClient = RestClient.create(seatInventoryUrl);
    }

    @GetMapping("/showtime/{showtimeId}")
    public ResponseEntity<List<Map<String, Object>>> getSeats(
            @PathVariable Long showtimeId) {

        List<Map<String, Object>> seats = restClient.get()
                .uri("/api/seats/showtime/{showtimeId}", showtimeId)
                .retrieve()
                .body(
                    new org.springframework.core.ParameterizedTypeReference<
                        List<Map<String, Object>>>() {}
                );

        return ResponseEntity.ok(seats);
    }
}
