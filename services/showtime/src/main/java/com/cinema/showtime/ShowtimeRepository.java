package com.cinema.showtime;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ShowtimeRepository
        extends JpaRepository<Showtime, Long> {

    List<Showtime> findByHallId(Long hallId);

    List<Showtime> findByStatus(String status);
}
