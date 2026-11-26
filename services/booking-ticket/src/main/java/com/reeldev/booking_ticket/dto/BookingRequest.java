package com.reeldev.booking_ticket.dto;

public class BookingRequest {
    private Long userId;
    private Long movieId;
    private String showTime;
    private String seatNumber;

    //Constructor
    public BookingRequest(){
    }

    public Long getUserId(){
        return userId;
    }
    public void setUserId(Long userId){
        this.userId = userId;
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
    
    public String getSeatNumber(){
        return seatNumber;
    }
    public void setSeatNumber(String seatNumber){
        this.seatNumber = seatNumber;
    }

}
