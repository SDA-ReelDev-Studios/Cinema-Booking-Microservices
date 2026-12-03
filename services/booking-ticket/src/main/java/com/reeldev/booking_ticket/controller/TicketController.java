
package com.reeldev.booking_ticket.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.reeldev.booking_ticket.model.Ticket;
import com.reeldev.booking_ticket.service.TicketService;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = {"http://localhost:5500", "http://127.0.0.1:5500"})
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // Get all tickets, or only the tickets of one user when userId is given
    @GetMapping
    public List<Ticket> getAllTickets(
            @RequestParam(required = false) Long userId) {

        return userId == null
                ? ticketService.getAllTickets()
                : ticketService.getTicketsByUserId(userId);
    }

    // Get a ticket by ticket ID
    @GetMapping("/{ticketId}")
    public Ticket getTicketById(@PathVariable Long ticketId) {
        return ticketService.getTicketById(ticketId);
    }

    // Get all tickets belonging to a booking
    @GetMapping("/booking/{bookingId}")
    public List<Ticket> getTicketsByBookingId(
            @PathVariable Long bookingId) {
        return ticketService.getTicketsByBookingId(bookingId);
    }

    // Validate a ticket
    @PostMapping("/{ticketId}/validate")
    public Ticket validateTicket(@PathVariable Long ticketId) {
        return ticketService.validateTicket(ticketId);
    }
}
