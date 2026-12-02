package com.reeldev.booking_ticket.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.reeldev.booking_ticket.model.Booking;
public interface BookingRepository extends JpaRepository<Booking, Long> {

}
