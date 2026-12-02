package com.reeldev.booking_ticket.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.reeldev.booking_ticket.dto.BookingRequest;
import com.reeldev.booking_ticket.dto.PaymentRequest;
import com.reeldev.booking_ticket.model.Booking;
import com.reeldev.booking_ticket.model.BookingStatus;
import com.reeldev.booking_ticket.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = {"http://localhost:5500", "http://127.0.0.1:5500"})
public class BookingController {

    private final BookingService bookingService;

    // Inject Seat Inventory URL from environment variable (Docker) or fallback to localhost
    @Value("${seat.inventory.url:http://localhost:8084}")
    private String seatInventoryUrl;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Get all bookings
    @GetMapping
    public List<Booking> getAllBooking() {
        return bookingService.getAllBookings();
    }

    // Get booking by ID
    @GetMapping("/{bookingId}")
    public Booking getBookingByID(@PathVariable Long bookingId) {
        return bookingService.getBookingById(bookingId);
    }

    // Create a booking
    @PostMapping
    public Booking createBooking(@RequestBody BookingRequest request) {

        Booking booking = new Booking();

        booking.setUserId(request.getUserId());
        booking.setMovieId(request.getMovieId());
        booking.setMovieTitle(request.getMovieTitle());

        Long showtimeId = request.getShowtimeId() == null
            ? 1L
            : request.getShowtimeId();

        booking.setShowtimeId(showtimeId);

        // Handle potential null showTime to prevent 500 error
        if (request.getShowTime() != null) {
            booking.setShowTime(LocalDateTime.parse(request.getShowTime()));
        } else {
            booking.setShowTime(LocalDateTime.now());
        }

        List<String> seats = request.getSeatNumbers() == null
                ? new ArrayList<>()
                : new ArrayList<>(request.getSeatNumbers());

        booking.setSeatNumbers(seats);

        // Automatically calculate ticket price: RM15 per seat
        BigDecimal pricePerSeat = new BigDecimal("15.00");

        BigDecimal totalPrice = pricePerSeat.multiply(
                BigDecimal.valueOf(seats.size())
        );

        booking.setTotalPrice(totalPrice);

        booking.setBookingTime(LocalDateTime.now());
        booking.setBookingStatus(BookingStatus.PENDING);

        // Booking Reference is generated inside BookingService
        // Note: If BookingService internally calls Seat Inventory, it needs the URL.
        // If it's called here, you can pass the seatInventoryUrl variable.
        return bookingService.createBooking(booking);
    }

    // Update a booking
    @PutMapping("/{bookingId}")
    public Booking updatedBooking(
            @PathVariable Long bookingId,
            @RequestBody Booking booking) {

        return bookingService.updateBooking(bookingId, booking);
    }

    // Cancel a booking
    @DeleteMapping("/{bookingId}")
    public Booking deleteBooking(@PathVariable Long bookingId) {
        return bookingService.cancelBooking(bookingId);
    }

    // Check booking status
    @GetMapping("/{bookingId}/status")
    public BookingStatus checkBookingStatus(
            @PathVariable Long bookingId) {

        return bookingService.checkBookingStatus(bookingId);
    }

    // Pay for booking through Payment Service
    @PostMapping("/{bookingId}/pay")
    public ResponseEntity<Booking> payForBooking(
            @PathVariable Long bookingId,
            @RequestBody PaymentRequest request) {

        Booking paidBooking = bookingService.payForBooking(
                bookingId,
                request.getPaymentType(),
                request.getCustomerEmail(),
                request.getCustomerPhone(),
                request.getCardLast4()
        );

        return ResponseEntity.ok(paidBooking);
    }

    // Handle booking and payment errors
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleIllegalStateException(
            IllegalStateException exception) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }
}