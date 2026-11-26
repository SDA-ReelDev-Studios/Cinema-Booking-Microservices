package com.reeldev.booking_ticket.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;


import com.reeldev.booking_ticket.model.Ticket;
import com.reeldev.booking_ticket.service.TicketService;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private TicketService ticketService;

    public TicketController(TicketService ticketService){
        this.ticketService = ticketService;
    }
   
    @GetMapping
    public List<Ticket> getAllTickets(){
        return ticketService.getAllTickets();
    }
    
    //Get a Ticket by ID
    public Ticket getTicketById(@PathVariable Long ticketId){
        return ticketService.getTicketById(ticketId);
    }

     //Get a Ticket by bookingId
     @GetMapping("/api/tickets/booking/{bookingId}")
     public Ticket getTicketFromBookingId(@PathVariable Long bookingId){
        return ticketService.getTicketById(bookingId);
     }

    //Validate a ticket
    @PostMapping
    public Ticket validateTicket(@PathVariable Long ticketId){
        return ticketService.validateTicket(ticketId);
    }




}
