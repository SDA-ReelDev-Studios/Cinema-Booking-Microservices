package com.reeldev.seat_inventory.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // testing

@JsonIgnoreProperties(ignoreUnknown = true) // testing

public class PaymentEvent {
    private String bookingRef;
    private Long showtimeId;
    private List<String> seatNumbers;

    public String getBookingRef() { return bookingRef; }
    public void setBookingRef(String bookingRef) { this.bookingRef = bookingRef; }

    public Long getShowtimeId() { return showtimeId; }
    public void setShowtimeId(Long showtimeId) { this.showtimeId = showtimeId; }

    public List<String> getSeatNumbers() { return seatNumbers; }
    public void setSeatNumbers(List<String> seatNumbers) { this.seatNumbers = seatNumbers; }
}
