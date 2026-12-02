package com.reeldev.seat_inventory.repository;

import com.reeldev.seat_inventory.model.Seat;
import com.reeldev.seat_inventory.model.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByShowtimeIdOrderBySeatNumberAsc(Long showtimeId);
    List<Seat> findByShowtimeIdAndSeatNumberIn(Long showtimeId, List<String> seatNumbers);
    List<Seat> findByBookingRef(String bookingRef);
    List<Seat> findByStatusAndLockExpiresAtBefore(SeatStatus status, LocalDateTime now);
}