package com.reeldev.booking_ticket.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


@Entity
@Table(name = "bookings")
public class Booking {

 	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;
    private String bookingTime;
    private Long userId;
    private Long movieId;
    private String movieTitle;
    private Long seatId;
    private String seatNumber;
	@Enumerated(EnumType.STRING)
	private BookingStatus bookingStatus;

    	public Booking() {
	    	this.bookingStatus = BookingStatus.PENDING;
	    }

	    public Booking(String bookingTime, Long userId, Long movieId, 
			           String movieTitle, Long seatId, String seatNumber) {
	        this.bookingTime = bookingTime;
	        this.userId = userId;
	        this.movieId = movieId;
	        this.movieTitle = movieTitle;
	        this.seatId = seatId;
	        this.seatNumber = seatNumber;
			this.bookingStatus = BookingStatus.PENDING;
	    }

	    public Long getBookingId(){
	        return bookingId;
	    }
	    public void setBookingId(Long bookingId) {
	        this.bookingId = bookingId;
	    }

	    public String getBookingTime(){
	        return bookingTime;
	    }
	    public void setBookingTime(String bookingTime){
	        this.bookingTime = bookingTime;
	    }
	    
	    public Long getUserId(){
	        return userId;
	    }
	    public void setUserId(Long userId) {
	        this.userId = userId;
	    }
	    
	    public Long getMovieId(){
	        return movieId;
	    }
	    public void setMovieId(Long movieId) {
	        this.movieId = movieId;
	    }
	    
	    public String getMovieTitle(){
	        return movieTitle;
	    }
	    public void setMovieTitle(String movieTitle){
	        this.movieTitle = movieTitle;
	    }
	    
	    public Long getSeatId(){
	        return seatId;
	    }
	    public void setSeatId(Long seatId) {
	        this.seatId = seatId;
	    }
	    
	    public String getSeatNumber(){
	        return seatNumber;
	    }
	    public void setSeatNumber(String seatNumber){
	        this.seatNumber = seatNumber;
	    }
	    
	    public BookingStatus getBookingStatus() {
	    	return bookingStatus;
	    }
	    public void setBookingStatus(BookingStatus bookingStatus) {
	    	this.bookingStatus = bookingStatus;
	    }
}