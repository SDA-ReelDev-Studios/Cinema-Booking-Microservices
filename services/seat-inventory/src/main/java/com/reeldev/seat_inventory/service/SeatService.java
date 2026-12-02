package com.reeldev.seat_inventory.service;

import com.reeldev.seat_inventory.dto.LockSeatsRequest;
import com.reeldev.seat_inventory.model.Seat;
import com.reeldev.seat_inventory.model.SeatStatus;
import com.reeldev.seat_inventory.repository.SeatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SeatService {

    private static final Logger log = LoggerFactory.getLogger(SeatService.class);

    private final SeatRepository seatRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public SeatService(SeatRepository seatRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.seatRepository = seatRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public int initializeSeats(Long showtimeId, int rows, int cols) {
        if (!seatRepository.findByShowtimeIdOrderBySeatNumberAsc(showtimeId).isEmpty()) {
            throw new IllegalStateException("Seats already initialized for showtime " + showtimeId);
        }
        List<Seat> seats = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            char rowChar = (char) ('A' + r);
            String type = (r >= rows - 2) ? "VIP" : "STANDARD";
            for (int c = 1; c <= cols; c++) {
                seats.add(new Seat(showtimeId, rowChar + String.valueOf(c), type, SeatStatus.AVAILABLE));
            }
        }
        seatRepository.saveAll(seats);
        return seats.size();
    }

    public List<Seat> getSeatsByShowtime(Long showtimeId) {
        return seatRepository.findByShowtimeIdOrderBySeatNumberAsc(showtimeId);
    }

    @Transactional
    public LocalDateTime lockSeats(LockSeatsRequest req) {
        List<Seat> seats = seatRepository.findByShowtimeIdAndSeatNumberIn(req.getShowtimeId(), req.getSeatNumbers());

        if (seats.size() != req.getSeatNumbers().size()) {
            throw new IllegalArgumentException("One or more seat numbers do not exist.");
        }

        LocalDateTime now = LocalDateTime.now();
        for (Seat seat : seats) {
            boolean isActivelyLocked = seat.getStatus() == SeatStatus.LOCKED
                    && seat.getLockExpiresAt() != null
                    && seat.getLockExpiresAt().isAfter(now);

            if (seat.getStatus() == SeatStatus.BOOKED || isActivelyLocked) {
                throw new IllegalStateException("Seat " + seat.getSeatNumber() + " is already locked or booked.");
            }
        }

        LocalDateTime expiresAt = now.plusMinutes(5);
        for (Seat seat : seats) {
            seat.setStatus(SeatStatus.LOCKED);
            seat.setLockedByUserId(req.getUserId());
            seat.setBookingRef(req.getBookingRef());
            seat.setLockExpiresAt(expiresAt);
        }
        seatRepository.saveAll(seats);
        return expiresAt;
    }

    @Transactional
    public void confirmBookingSeats(String bookingRef) {
        List<Seat> seats = seatRepository.findByBookingRef(bookingRef);
        for (Seat seat : seats) {
            if (seat.getStatus() == SeatStatus.LOCKED) {
                seat.setStatus(SeatStatus.BOOKED);
                seat.setLockExpiresAt(null);
            }
        }
        seatRepository.saveAll(seats);
        log.info("Seats permanently BOOKED for bookingRef={}", bookingRef);
    }

    @Transactional
    public void releaseSeats(String bookingRef) {
        List<Seat> seats = seatRepository.findByBookingRef(bookingRef);
        for (Seat seat : seats) {
            if (seat.getStatus() == SeatStatus.LOCKED) {
                seat.setStatus(SeatStatus.AVAILABLE);
                seat.setLockedByUserId(null);
                seat.setBookingRef(null);
                seat.setLockExpiresAt(null);
            }
        }
        seatRepository.saveAll(seats);
        log.info("Seats RELEASED back to AVAILABLE for bookingRef={}", bookingRef);
    }

    @Scheduled(fixedRate = 15000)
    @Transactional
    public void releaseExpiredLocks() {
        List<Seat> expiredSeats = seatRepository.findByStatusAndLockExpiresAtBefore(
                SeatStatus.LOCKED, LocalDateTime.now());

        if (!expiredSeats.isEmpty()) {
            for (Seat seat : expiredSeats) {
                String expiredRef = seat.getBookingRef();
                seat.setStatus(SeatStatus.AVAILABLE);
                seat.setLockedByUserId(null);
                seat.setBookingRef(null);
                seat.setLockExpiresAt(null);

                if (expiredRef != null) {
                    try {
                        String msg = String.format("{\"bookingRef\":\"%s\",\"reason\":\"LOCK_EXPIRED\"}", expiredRef);
                        kafkaTemplate.send("seat-released", msg);
                    } catch (Exception e) {
                        log.warn("Kafka not available yet, skipped sending seat-released event.");
                    }
                }
            }
            seatRepository.saveAll(expiredSeats);
            log.info("Auto-released {} expired seats.", expiredSeats.size());
        }
    }
}
