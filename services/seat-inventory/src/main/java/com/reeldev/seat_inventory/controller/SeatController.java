package com.reeldev.seat_inventory.controller;

import com.reeldev.seat_inventory.dto.InitSeatsRequest;
import com.reeldev.seat_inventory.dto.LockSeatsRequest;
import com.reeldev.seat_inventory.model.Seat;
import com.reeldev.seat_inventory.service.SeatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seats")
@CrossOrigin(origins = {"http://localhost:5500", "http://127.0.0.1:5500"}) // testing
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @PostMapping("/initialize")
    public ResponseEntity<?> initializeSeats(@RequestBody InitSeatsRequest request) {
        try {
            int count = seatService.initializeSeats(request.getShowtimeId(), request.getRows(), request.getCols());
            return ResponseEntity.ok(Map.of("message", count + " seats initialized", "showtimeId", request.getShowtimeId()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/showtime/{showtimeId}")
    public ResponseEntity<List<Seat>> getShowtimeSeats(@PathVariable Long showtimeId) {
        return ResponseEntity.ok(seatService.getSeatsByShowtime(showtimeId));
    }

    @PostMapping("/lock")
    public ResponseEntity<?> lockSeats(@RequestBody LockSeatsRequest request) {
        try {
            LocalDateTime expiresAt = seatService.lockSeats(request);
            return ResponseEntity.ok(Map.of(
                    "status", "LOCKED",
                    "bookingRef", request.getBookingRef(),
                    "expiresAt", expiresAt.toString()
            ));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/release/{bookingRef}")
    public ResponseEntity<?> releaseSeats(@PathVariable String bookingRef) {
        seatService.releaseSeats(bookingRef);
        return ResponseEntity.ok(Map.of("status", "RELEASED", "bookingRef", bookingRef));
    }
}