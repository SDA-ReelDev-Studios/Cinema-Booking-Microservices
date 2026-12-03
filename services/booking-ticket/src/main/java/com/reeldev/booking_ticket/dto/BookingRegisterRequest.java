package com.reeldev.booking_ticket.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Sent by the seat-selection page after it has locked the seats in Seat Inventory.
 * The Booking service only records the booking; it does not lock the seats again.
 */
public record BookingRegisterRequest(
        String bookingRef,
        Long userId,
        Long movieId,
        String movieTitle,
        Long showtimeId,
        String showTime,
        String cinemaPlace,
        List<String> seatNumbers,
        BigDecimal totalPrice) {
}
