package com.reeldev.booking_ticket.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.reeldev.booking_ticket.model.Ticket;
import com.reeldev.booking_ticket.model.TicketStatus;
import com.reeldev.booking_ticket.repository.TicketRepository;

@Service 
public class TicketService {
    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository){
        this.ticketRepository = ticketRepository;
    }
    public List<Ticket> getAllTickets(){
        return ticketRepository.findAll();
    }
   public List<Ticket> getTicketsByBookingId(Long bookingId) {
    return ticketRepository.findAllByBookingId(bookingId);
}
    
    //Generate a ticket
    public Ticket generateTicket(Ticket ticket){
        if(ticket == null){
            throw new IllegalArgumentException("Ticket cannot be null");
        }
        return ticketRepository.save(ticket);
    }

    public Ticket getTicketById(Long ticketId){
        return ticketRepository.findById(ticketId).orElseThrow(()
    -> new IllegalArgumentException("Ticket with ID " + ticketId + "not found"));
    }

    // Update a ticket
    public Ticket updateTicket(Long TicketId, Ticket updatedTicket){
        Ticket existingTicket = ticketRepository.findById(TicketId).orElseThrow(()
    -> new IllegalArgumentException("Ticket with ID " + TicketId + " not found"));
        existingTicket.setBookingId(updatedTicket.getBookingId());
        existingTicket.setIssuedDate(updatedTicket.getIssuedDate());
        existingTicket.setSeatNumber(updatedTicket.getSeatNumber());
        existingTicket.setTicketStatus(updatedTicket.getTicketStatus());
        return ticketRepository.save(existingTicket);
    }

    //Cancel a ticket
    public Ticket cancelTicket(Long TicketId){
        Ticket existingTicket = ticketRepository.findById(TicketId).orElseThrow(()
        -> new IllegalArgumentException("Ticket ID cannot be null"));
        ticketRepository.delete(existingTicket);
        return existingTicket;
    }

    //Validate a ticket
    public Ticket validateTicket(Long TicketId){
        Ticket existingTicket = ticketRepository.findById(TicketId).orElseThrow(()
        -> new IllegalArgumentException("Ticket ID cannot be null"));
        if(existingTicket.getTicketStatus() != TicketStatus.ACTIVE){
            throw new IllegalArgumentException("Ticket is not valid");
        }
        existingTicket.setTicketStatus(TicketStatus.USED);
        return ticketRepository.save(existingTicket);
    }
}