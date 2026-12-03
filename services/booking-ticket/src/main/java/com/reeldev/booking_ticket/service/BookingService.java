
package com.reeldev.booking_ticket.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reeldev.booking_ticket.client.PaymentClient;
import com.reeldev.booking_ticket.client.SeatInventoryClient;
import com.reeldev.booking_ticket.dto.BookingRegisterRequest;
import com.reeldev.booking_ticket.event.BookingEventProducer;
import com.reeldev.booking_ticket.model.Booking;
import com.reeldev.booking_ticket.model.BookingStatus;
import com.reeldev.booking_ticket.model.Ticket;
import com.reeldev.booking_ticket.model.TicketStatus;
import com.reeldev.booking_ticket.repository.BookingRepository;
import com.reeldev.booking_ticket.repository.TicketRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final BookingEventProducer bookingEventProducer;
    private final PaymentClient paymentClient;
    private final SeatInventoryClient seatInventoryClient;

    public BookingService(
            BookingRepository bookingRepository,
            TicketRepository ticketRepository,
            BookingEventProducer bookingEventProducer,
            PaymentClient paymentClient,
            SeatInventoryClient seatInventoryClient) {

        this.bookingRepository = bookingRepository;
        this.ticketRepository = ticketRepository;
        this.bookingEventProducer = bookingEventProducer;
        this.paymentClient = paymentClient;
        this.seatInventoryClient = seatInventoryClient;
    }

    // Generate a unique 6-digit ticket code
    private Long generateTicketCode() {

        Long ticketCode;

        do {
            ticketCode = ThreadLocalRandom.current()
                    .nextLong(100000, 1000000);

        } while (ticketRepository.existsByTicketCode(ticketCode));

        return ticketCode;
    }

    // Get all bookings
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // Get the bookings of one user
    public List<Booking> getBookingsByUserId(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    // Create a new booking
    @Transactional
    public Booking createBooking(Booking booking) {

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking cannot be null"
            );
        }

        if (booking.getUserId() == null) {
            throw new IllegalArgumentException(
                    "User ID is required"
            );
        }

        if (booking.getMovieId() == null) {
            throw new IllegalArgumentException(
                    "Movie ID is required"
            );
        }

        if (booking.getSeatNumbers() == null
                || booking.getSeatNumbers().isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one seat must be selected"
            );
        }

        if (booking.getShowtimeId() == null) {
            booking.setShowtimeId(1L);
        }

        if (booking.getBookingReferences() == null
                || booking.getBookingReferences().isBlank()) {

            booking.setBookingReferences(
                    "BK-" + UUID.randomUUID()
            );
        }

        if (booking.getBookingTime() == null) {
            booking.setBookingTime(LocalDateTime.now());
        }

        if (booking.getTotalPrice() == null
                || booking.getTotalPrice().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Booking total price must be greater than zero"
            );
        }

        booking.setBookingStatus(BookingStatus.PENDING);

        // Lock seats in Seat Inventory first
        seatInventoryClient.lockSeats(
                booking.getShowtimeId(),
                booking.getUserId(),
                booking.getBookingReferences(),
                booking.getSeatNumbers()
        );

        // Save booking after seats are locked
        try {
            return bookingRepository.save(booking);

        } catch (RuntimeException e) {

            // Release seats if saving booking fails
            try {
                seatInventoryClient.releaseSeats(
                        booking.getBookingReferences()
                );

            } catch (RuntimeException releaseError) {
                e.addSuppressed(releaseError);
            }

            throw e;
        }
    }

    // Find booking by ID
    public Booking getBookingById(Long bookingId) {

        return bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Booking with ID " + bookingId + " not found"
                        ));
    }

    // get booking by booking reference
    public Booking getBookingByReference(String bookingReference) {
    return bookingRepository.findByBookingReferences(bookingReference)
            .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingReference));
}
    // Record a booking whose seats were already locked by the seat-selection page.
    // Seats are NOT locked again here. The booking is confirmed when payment-succeeded arrives.
    @Transactional
    public Booking registerSeatLockBooking(BookingRegisterRequest request) {

        if (request == null
                || request.bookingRef() == null || request.bookingRef().isBlank()) {
            throw new IllegalArgumentException("Booking reference is required");
        }

        if (request.userId() == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (request.movieId() == null) {
            throw new IllegalArgumentException("Movie ID is required");
        }

        if (request.showTime() == null || request.showTime().isBlank()) {
            throw new IllegalArgumentException("Show time is required");
        }

        if (request.seatNumbers() == null || request.seatNumbers().isEmpty()) {
            throw new IllegalArgumentException("At least one seat is required");
        }

        if (request.totalPrice() == null
                || request.totalPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Booking total price must be greater than zero");
        }

        // Calling register twice with the same reference returns the same booking
        Optional<Booking> existing =
                bookingRepository.findByBookingReferences(request.bookingRef());

        if (existing.isPresent()) {
            return existing.get();
        }

        Booking booking = new Booking();
        booking.setBookingReferences(request.bookingRef());
        booking.setUserId(request.userId());
        booking.setMovieId(request.movieId());
        booking.setMovieTitle(request.movieTitle());
        booking.setShowtimeId(request.showtimeId() == null ? 1L : request.showtimeId());
        booking.setCinemaPlace(request.cinemaPlace());
        booking.setShowTime(LocalDateTime.parse(request.showTime()));
        booking.setSeatNumbers(request.seatNumbers());
        booking.setTotalPrice(request.totalPrice());
        booking.setBookingTime(LocalDateTime.now());
        booking.setBookingStatus(BookingStatus.PENDING);
        booking.setConfirmOnPayment(true);

        return bookingRepository.save(booking);
    }

    // Called when payment-succeeded arrives: confirm the booking and create its tickets.
    // Bookings paid through POST /{id}/pay confirm themselves, so they are left alone.
    @Transactional
    public void confirmPaidBooking(String bookingReference) {

        Optional<Booking> found =
                bookingRepository.findByBookingReferences(bookingReference);

        if (found.isEmpty()) {
            System.out.println("No booking found for " + bookingReference
                    + ". Nothing to confirm.");
            return;
        }

        Booking booking = found.get();

        if (!Boolean.TRUE.equals(booking.getConfirmOnPayment())
                || booking.getBookingStatus() != BookingStatus.PENDING) {
            return;
        }

        confirmBooking(booking.getBookingId());
    }

    // Update a booking
    @Transactional
    public Booking updateBooking(
            Long bookingId,
            Booking updatedBooking) {

        if (updatedBooking == null) {
            throw new IllegalArgumentException(
                    "Updated booking cannot be empty"
            );
        }

        Booking existingBooking = getBookingById(bookingId);

        if (existingBooking.getBookingStatus()
                == BookingStatus.CANCELLED) {

            throw new IllegalStateException(
                    "Cancelled booking cannot be updated"
            );
        }

        existingBooking.setUserId(updatedBooking.getUserId());
        existingBooking.setMovieId(updatedBooking.getMovieId());
        existingBooking.setMovieTitle(updatedBooking.getMovieTitle());
        existingBooking.setCinemaPlace(updatedBooking.getCinemaPlace());
        existingBooking.setShowTime(updatedBooking.getShowTime());
        existingBooking.setSeatNumbers(updatedBooking.getSeatNumbers());
        existingBooking.setTotalPrice(updatedBooking.getTotalPrice());

        return bookingRepository.save(existingBooking);
    }

    // Confirm booking and generate tickets
    @Transactional
    public Booking confirmBooking(Long bookingId) {

        Booking booking = getBookingById(bookingId);

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING Booking can be confirmed"
            );
        }

        if (booking.getSeatNumbers() == null
                || booking.getSeatNumbers().isEmpty()) {

            throw new IllegalStateException(
                    "Cannot confirm booking without selected seats"
            );
        }

        List<Ticket> existingTickets =
                ticketRepository.findAllByBookingId(bookingId);

        if (!existingTickets.isEmpty()) {
            throw new IllegalStateException(
                    "Tickets already exist for this booking"
            );
        }

        // Generate one ticket for each seat
        for (String seatNumber : booking.getSeatNumbers()) {

            Ticket ticket = new Ticket(
                    null,
                    generateTicketCode(),
                    booking.getBookingId(),
                    LocalDateTime.now().toString(),
                    seatNumber
            );

            ticketRepository.save(ticket);
        }

        // Update booking status
        booking.setBookingStatus(BookingStatus.CONFIRMED);

        Booking savedBooking = bookingRepository.save(booking);

        // Send Booking Confirmed event to Kafka
        bookingEventProducer.sendBookingConfirmed(savedBooking);

        return savedBooking;
    }

    // Cancel booking and all related tickets
    @Transactional
    public Booking cancelBooking(Long bookingId) {

        Booking existingBooking = getBookingById(bookingId);

        if (existingBooking.getBookingStatus()
                == BookingStatus.CANCELLED) {

            throw new IllegalStateException(
                    "Booking is already cancelled"
            );
        }

        // Update booking status
        existingBooking.setBookingStatus(BookingStatus.CANCELLED);

        // Cancel all tickets belonging to this booking
        List<Ticket> tickets =
                ticketRepository.findAllByBookingId(bookingId);

        for (Ticket ticket : tickets) {
            ticket.setTicketStatus(TicketStatus.CANCELLED);
            ticketRepository.save(ticket);
        }

        Booking savedBooking = bookingRepository.save(existingBooking);

        // Release locked seats only if a booking reference exists
        if (existingBooking.getBookingReferences() != null
                && !existingBooking.getBookingReferences().isBlank()) {

            seatInventoryClient.releaseSeats(
                    existingBooking.getBookingReferences()
            );
        }

        // Send Booking Cancelled event to Kafka
        bookingEventProducer.sendBookingCancelled(savedBooking);

        return savedBooking;
    }

    // Check booking status
    public BookingStatus checkBookingStatus(Long bookingId) {

        Booking booking = getBookingById(bookingId);

        return booking.getBookingStatus();
    }

    // Pay for booking through Payment Service
    @Transactional
    public Booking payForBooking(
            Long bookingId,
            String paymentType,
            String customerEmail,
            String customerPhone,
            String cardLast4) {

        Booking booking = getBookingById(bookingId);

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING bookings can be paid"
            );
        }

        if (booking.getBookingReferences() == null
                || booking.getBookingReferences().isBlank()) {

            booking.setBookingReferences(
                    "BK-" + UUID.randomUUID()
            );
        }

        if (booking.getTotalPrice() == null
                || booking.getTotalPrice().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalStateException(
                    "Booking total price must be greater than zero"
            );
        }

        PaymentClient.PaymentResponse payment =
                paymentClient.makePayment(
                        booking.getBookingReferences(),
                        booking.getUserId(),
                        booking.getTotalPrice(),
                        paymentType,
                        customerEmail,
                        customerPhone,
                        cardLast4
                );

        if (payment == null
                || !"SUCCESS".equalsIgnoreCase(payment.status())) {

            throw new IllegalStateException(
                    payment == null
                            ? "Payment service returned no response"
                            : "Payment failed: " + payment.message()
            );
        }

        return confirmBooking(bookingId);
    }
}
