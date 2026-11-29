package com.reeldev.payment.exception;

public class BookingAlreadyPaidException extends RuntimeException {

    public BookingAlreadyPaidException(String bookingReference) {
        super("Booking " + bookingReference + " has already been paid");
    }
}