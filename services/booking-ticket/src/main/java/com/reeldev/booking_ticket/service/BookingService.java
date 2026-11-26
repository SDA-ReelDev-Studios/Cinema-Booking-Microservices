package com.reeldev.booking_ticket.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reeldev.booking_ticket.model.Booking;
import com.reeldev.booking_ticket.model.BookingStatus;
import com.reeldev.booking_ticket.model.Ticket;
import com.reeldev.booking_ticket.model.TicketStatus;
import com.reeldev.booking_ticket.repository.BookingRepository;
import com.reeldev.booking_ticket.repository.TicketRepository;

@Service 
public class BookingService{
   private final BookingRepository bookingRepository;
   private final TicketRepository ticketRepository;

    public BookingService(BookingRepository bookingRepository, TicketRepository ticketRepository) {
        this.bookingRepository = bookingRepository;
        this.ticketRepository = ticketRepository;
    }

    private Long generateTicketCode(){
        Long ticketCode;
     do {
        ticketCode = ThreadLocalRandom.current()
                .nextLong(100000, 1000000);

    } while (ticketRepository.existsByTicketCode(ticketCode));

    return ticketCode;
    }

    public List <Booking> getAllBookings(){
        return bookingRepository.findAll();
    }

    // Create a new booking
    public Booking createBooking(Booking booking){
        if(booking == null){
            throw new IllegalArgumentException("Booking cannot be null");
        }
        return bookingRepository.save(booking);
    }

    // Find Book by Id
    public Booking getBookingById(Long BookingId){
        return bookingRepository.findById(BookingId).orElseThrow(() 
        -> new IllegalArgumentException("Booking with ID " + BookingId + " not found"));
    }

    // Update a booking
    public Booking updateBooking(Long BookingId, Booking updatedBooking){
        Booking existingBooking = bookingRepository.findById(BookingId).orElseThrow(() 
        -> new IllegalArgumentException("Booking with ID " + BookingId + " not found"));
        existingBooking.setUserId(updatedBooking.getUserId());
        existingBooking.setMovieId(updatedBooking.getMovieId());
        existingBooking.setMovieTitle(updatedBooking.getMovieTitle());
        existingBooking.setBookingTime(updatedBooking.getBookingTime());
        existingBooking.setBookingStatus(updatedBooking.getBookingStatus());
        return bookingRepository.save(existingBooking);
    }

   @Transactional
    public Booking confirmBooking(Long bookingId) {
    Booking booking = getBookingById(bookingId);

    if (booking.getBookingStatus() != BookingStatus.PENDING) {
        throw new IllegalStateException(
            "Only PENDING Booking can be confirmed"
        );
    }

    if (ticketRepository.existsByBookingId(bookingId)) {
        throw new IllegalStateException("Ticket exists already!");
    }

    booking.setBookingStatus(BookingStatus.CONFIRMED);

    Ticket ticket = new Ticket(
        null,
        generateTicketCode(),
        booking.getBookingId(),
        LocalDateTime.now().toString(),
        booking.getSeatNumber()
    );

    ticketRepository.save(ticket);

    return bookingRepository.save(booking);
    }
    
    @Transactional
    // Cancel a booking
    public Booking cancelBooking(Long BookingId){
        Booking exisitingBooking = bookingRepository.findById(BookingId).orElseThrow(()
        -> new IllegalArgumentException("Bookinng ID cannot be null"));
        exisitingBooking.setBookingStatus(BookingStatus.CANCELLED);
        ticketRepository.findByBookingId(BookingId) // change ticketstatus if cancelled
            .ifPresent(ticket ->{
                ticket.setTicketStatus(TicketStatus.CANCELLED);
                ticketRepository.save(ticket);
            });
        return bookingRepository.save(exisitingBooking);
    }

    //Check a booking status
    public BookingStatus checkBookingStatus(Long BookingId){
     Booking existingBooking = bookingRepository.findById(BookingId).orElseThrow(()
        -> new IllegalArgumentException("Booking ID cannot be null"));
        return existingBooking.getBookingStatus();
    }

}