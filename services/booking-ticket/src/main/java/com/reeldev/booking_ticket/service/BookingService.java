
package com.reeldev.booking_ticket.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reeldev.booking_ticket.client.PaymentClient;
import com.reeldev.booking_ticket.client.SeatInventoryClient;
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
