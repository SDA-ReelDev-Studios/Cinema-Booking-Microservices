package com.reeldev.booking_ticket.dto;

public class TicketResponse {

    private Long ticketId;
    private Long bookingId;
    private Long ticketCode;
    private String seatNumber;
    private String status;

    public TicketResponse(){
    }

    public Long getTicketId() {
        return ticketId;
    }
    public void setTicketId(Long ticketId){
        this.ticketId = ticketId;
    }

    public Long getbookingId(){
        return bookingId;
    }
    public void setBookingId(Long bookingId){
        this.bookingId = bookingId;
    }

    public Long getTicketCode(){
        return ticketCode;
    }
    public void setTicketCode(Long ticketCode){
        this.ticketCode = ticketCode;
    }

    public String getSeatNumber(){
        return seatNumber;
    }
    public void setSeatNumber(String seatNumber){
        this.seatNumber = seatNumber;
    }

    public String getStatus(){
        return status;
    }
    public void setStatus(String status){
        this.status = status;
    }

}
