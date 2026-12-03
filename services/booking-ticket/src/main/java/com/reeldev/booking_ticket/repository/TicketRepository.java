package com.reeldev.booking_ticket.repository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.reeldev.booking_ticket.model.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    boolean existsByTicketCode(Long ticketCode);

    boolean existsByBookingId(Long bookingId);

    Optional<Ticket> findByBookingId(Long bookingId);

    List<Ticket> findAllByBookingId(Long bookingId);

    List<Ticket> findAllByBookingIdIn(List<Long> bookingIds);
}