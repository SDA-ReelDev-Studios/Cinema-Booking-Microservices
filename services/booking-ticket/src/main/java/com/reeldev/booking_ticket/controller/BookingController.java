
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.reeldev.booking_ticket.dto.BookingRegisterRequest;
import com.reeldev.booking_ticket.dto.BookingRequest;
import com.reeldev.booking_ticket.dto.PaymentRequest;
import com.reeldev.booking_ticket.model.Booking;
import com.reeldev.booking_ticket.model.BookingStatus;
import com.reeldev.booking_ticket.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = {
        "http://localhost:5500",
        "http://127.0.0.1:5500"
})
public class BookingController {

    private final BookingService bookingService;

    // Inject Seat Inventory URL
    @Value("${seat.inventory.url:http://localhost:8084}")
    private String seatInventoryUrl;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Get all bookings, or only the bookings of one user when userId is given
    @GetMapping
    public List<Booking> getAllBookings(
            @RequestParam(required = false) Long userId) {

        return userId == null
                ? bookingService.getAllBookings()
                : bookingService.getBookingsByUserId(userId);
    }

    // Get booking by ID
    @GetMapping("/{bookingId}")
    public Booking getBookingById(@PathVariable Long bookingId) {
        return bookingService.getBookingById(bookingId);
    }

    // Get booking by booking reference (used by the payment pages)
    @GetMapping("/ref/{bookingReference}")
    public ResponseEntity<Booking> getBookingByReference(
            @PathVariable String bookingReference) {

        try {
            return ResponseEntity.ok(
                    bookingService.getBookingByReference(bookingReference));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // Record a booking after the seat-selection page has locked the seats
    @PostMapping("/register")
    public ResponseEntity<Booking> registerBooking(
            @RequestBody BookingRegisterRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bookingService.registerSeatLockBooking(request));
    }

    // Create a booking
    @PostMapping
    public Booking createBooking(@RequestBody BookingRequest request) {

        // Validate booking request
        if (request == null) {
            throw new IllegalArgumentException(
                    "Booking request cannot be empty");
        }

        if (request.getUserId() == null) {
            throw new IllegalArgumentException(
                    "User ID is required");
        }

        if (request.getMovieId() == null) {
            throw new IllegalArgumentException(
                    "Movie ID is required");
        }

        if (request.getShowTime() == null
                || request.getShowTime().isBlank()) {
            throw new IllegalArgumentException(
                    "Show time is required");
        }

        if (request.getSeatNumbers() == null
                || request.getSeatNumbers().isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one seat is required");
        }

        Booking booking = new Booking();

        booking.setUserId(request.getUserId());
        booking.setMovieId(request.getMovieId());
        booking.setMovieTitle(request.getMovieTitle());

        Long showtimeId = request.getShowtimeId() == null
                ? 1L
                : request.getShowtimeId();

        booking.setShowtimeId(showtimeId);

        booking.setShowTime(
                LocalDateTime.parse(request.getShowTime()));

        List<String> seats = new ArrayList<>(
                request.getSeatNumbers());

        booking.setSeatNumbers(seats);

        // Automatically calculate ticket price: RM15 per seat
        BigDecimal pricePerSeat = new BigDecimal("15.00");

        BigDecimal totalPrice = pricePerSeat.multiply(
                BigDecimal.valueOf(seats.size()));

        booking.setTotalPrice(totalPrice);

        booking.setBookingTime(LocalDateTime.now());
        booking.setBookingStatus(BookingStatus.PENDING);

        // Booking Reference is generated inside BookingService
        return bookingService.createBooking(booking);
    }

    // Update a booking
    @PutMapping("/{bookingId}")
    public Booking updateBooking(
            @PathVariable Long bookingId,
            @RequestBody Booking booking) {

        return bookingService.updateBooking(bookingId, booking);
    }

    // Cancel booking using PUT
    @PutMapping("/{bookingId}/cancel")
    public Booking cancelBooking(@PathVariable Long bookingId) {
        return bookingService.cancelBooking(bookingId);
    }

    // Keep DELETE endpoint for compatibility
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

        if (request == null) {
            throw new IllegalArgumentException(
                    "Payment request cannot be empty");
        }

        Booking paidBooking = bookingService.payForBooking(
                bookingId,
                request.getPaymentType(),
                request.getCustomerEmail(),
                request.getCustomerPhone(),
                request.getCardLast4());

        return ResponseEntity.ok(paidBooking);
    }

    // Handle booking and payment conflicts
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleIllegalStateException(
            IllegalStateException exception) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }

    // Handle invalid booking requests
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(
            IllegalArgumentException exception) {

        return ResponseEntity
                .badRequest()
                .body(exception.getMessage());
    }
}