package com.reeldev.booking_ticket.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.reeldev.booking_ticket.model.Booking;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingReferences(String bookingReferences);

    List<Booking> findByUserId(Long userId);
}
