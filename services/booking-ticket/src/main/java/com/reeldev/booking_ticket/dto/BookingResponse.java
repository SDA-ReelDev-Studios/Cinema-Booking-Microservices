package com.reeldev.booking_ticket.dto;

public class BookingResponse {
    
    private Long bookingId;
    private Long movieId;
    private String showTime;
    private String totalPrice;
    private String status;

    public BookingResponse(){
    }

    public Long getBookingId() {
        return bookingId;
    }
    public void setBookingId(Long bookingId){
        this.bookingId = bookingId;
    }

    public Long getmovieId(){
        return movieId;
    }
    public void setMovieId(Long movieId){
        this.movieId = movieId;
    }

    public String getShowTime(){
        return showTime;
    }
    public void setShowTime(String showTime){
        this.showTime = showTime;
    }

    public String getTotalPrice(){
        return totalPrice;
    }
    public void setTotalPrice(String totalPrice){
        this.totalPrice = totalPrice;
    }

        public String getStatus(){
        return status;
    }
    public void setStatus(String status){
        this.status = status;
    }
}
