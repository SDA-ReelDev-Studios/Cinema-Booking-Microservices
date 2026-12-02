package com.reeldev.booking_ticket.model;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ticketId;
    private Long ticketCode;
    private Long bookingId;
    private String issuedDate;
    private String seatNumber;
	@Enumerated(EnumType.STRING)
	private TicketStatus ticketStatus;

    public Ticket() {
        this.ticketStatus = TicketStatus.ACTIVE;
    }
    
    public Ticket(Long ticketId, Long ticketCode, Long bookingId, 
    			  String issuedDate, String seatNumber) {
    	this.ticketId = ticketId;
    	this.ticketCode = ticketCode;
    	this.bookingId = bookingId;
    	this.issuedDate = issuedDate;
    	this.seatNumber = seatNumber;
		this.ticketStatus = TicketStatus.ACTIVE;
    }
    
		public Long getTicketId(){
			return ticketId;
		}
		public void setTicketId(Long ticketId) {
			this.ticketId = ticketId;
		}
		
		public Long getTicketCode(){
			return ticketCode;
		}
		public void setTicketCode(Long ticketCode) {
			this.ticketCode = ticketCode;
		}
    
    	public Long getBookingId(){
    			return bookingId;
    	}
    	public void setBookingId(Long bookingId) {
    		this.bookingId = bookingId;
    	}
    	
       	public String getIssuedDate(){
			return issuedDate;
       	}
       	public void setIssuedDate(String issuedDate) {
       		this.issuedDate = issuedDate;
       	}
       	
       	public String getSeatNumber(){
			return seatNumber;
       	}
       	public void setSeatNumber(String seatNumber) {
       		this.seatNumber = seatNumber;
       	}

        public TicketStatus getTicketStatus() {
            return ticketStatus;
        }
        public void setTicketStatus(TicketStatus ticketStatus) {
            this.ticketStatus = ticketStatus;
        }	
}
