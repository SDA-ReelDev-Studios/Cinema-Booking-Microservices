
package com.reeldev.booking_ticket.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;

    private String bookingReferences;

    private Long userId;

    private Long movieId;

    private Long showtimeId;

    private String movieTitle;

    private String cinemaPlace;

    private LocalDateTime showTime;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "booking_seats",
            joinColumns = @JoinColumn(name = "booking_id")
    )
    @Column(nullable = false, name = "seat_number")
    private List<String> seatNumbers = new ArrayList<>();

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    private LocalDateTime bookingTime;

    private LocalDateTime paymentStartedAt;

    @Enumerated(EnumType.STRING)
    private BookingStatus bookingStatus = BookingStatus.PENDING;

    // true when the seats were locked by the seat-selection page and the payment is made on the
    // checkout page: such a booking is confirmed by the payment-succeeded event.
    private Boolean confirmOnPayment = false;

    // Default constructor
    public Booking() {
        this.seatNumbers = new ArrayList<>();
        this.bookingStatus = BookingStatus.PENDING;
    }

    // Parameterized constructor
    public Booking(
            String bookingReferences,
            Long userId,
            Long movieId,
            String movieTitle,
            String cinemaPlace,
            LocalDateTime showTime,
            List<String> seatNumbers,
            BigDecimal totalPrice) {

        this.bookingReferences = bookingReferences;
        this.userId = userId;
        this.movieId = movieId;
        this.movieTitle = movieTitle;
        this.cinemaPlace = cinemaPlace;
        this.showTime = showTime;

        this.seatNumbers = seatNumbers == null
                ? new ArrayList<>()
                : new ArrayList<>(seatNumbers);

        this.totalPrice = totalPrice;
        this.bookingTime = LocalDateTime.now();
        this.paymentStartedAt = null;
        this.bookingStatus = BookingStatus.PENDING;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getBookingReferences() {
        return bookingReferences;
    }

    public void setBookingReferences(String bookingReferences) {
        this.bookingReferences = bookingReferences;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getMovieId() {
        return movieId;
    }

    public void setMovieId(Long movieId) {
        this.movieId = movieId;
    }

    public Long getShowtimeId() {
        return showtimeId;
    }

    public void setShowtimeId(Long showtimeId) {
        this.showtimeId = showtimeId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public String getCinemaPlace() {
        return cinemaPlace;
    }

    public void setCinemaPlace(String cinemaPlace) {
        this.cinemaPlace = cinemaPlace;
    }

    public LocalDateTime getShowTime() {
        return showTime;
    }

    public void setShowTime(LocalDateTime showTime) {
        this.showTime = showTime;
    }

    public List<String> getSeatNumbers() {
        return seatNumbers;
    }

    public void setSeatNumbers(List<String> seatNumbers) {
        this.seatNumbers = seatNumbers == null
                ? new ArrayList<>()
                : new ArrayList<>(seatNumbers);
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }

    public void setBookingTime(LocalDateTime bookingTime) {
        this.bookingTime = bookingTime;
    }

    public LocalDateTime getPaymentStartedAt() {
        return paymentStartedAt;
    }

    public void setPaymentStartedAt(LocalDateTime paymentStartedAt) {
        this.paymentStartedAt = paymentStartedAt;
    }

    public Boolean getConfirmOnPayment() {
        return confirmOnPayment;
    }

    public void setConfirmOnPayment(Boolean confirmOnPayment) {
        this.confirmOnPayment = confirmOnPayment;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(BookingStatus bookingStatus) {
        this.bookingStatus = bookingStatus;
    }
}
