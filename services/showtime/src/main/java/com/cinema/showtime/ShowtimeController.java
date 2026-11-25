package com.cinema.showtime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = {
    "http://127.0.0.1:5500",
    "http://localhost:5500"
})
@RestController
@RequestMapping("/api/showtimes")
public class ShowtimeController {

    private final ShowtimeRepository showtimeRepository;
    private final RestClient restClient = RestClient.create();

    @Value("${movie.catalog.base-url}")
    private String movieCatalogBaseUrl;

    public ShowtimeController(
            ShowtimeRepository showtimeRepository) {
        this.showtimeRepository = showtimeRepository;
    }

    // GET all showtimes from MySQL
    @GetMapping
    public List<Showtime> getAllShowtimes() {
        return showtimeRepository.findAll();
    }

    // GET one showtime by ID
    @GetMapping("/{id}")
    public ResponseEntity<Showtime> getShowtimeById(
            @PathVariable Long id) {

        return showtimeRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // POST create a showtime
    @PostMapping
    public synchronized ResponseEntity<Showtime> createShowtime(
            @RequestBody Map<String, Object> data) {

        Showtime showtime = buildShowtime(data, null);

        Showtime saved = showtimeRepository.save(showtime);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(saved);
    }

    // PUT update an existing showtime
    @PutMapping("/{id}")
    public synchronized ResponseEntity<Showtime> updateShowtime(
            @PathVariable Long id,
            @RequestBody Map<String, Object> data) {

        Showtime existing = showtimeRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Showtime not found"));

        if ("CANCELLED".equals(existing.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot update a cancelled showtime");
        }

        // Validate a separate copy before saving
        Showtime updated = buildShowtime(data, existing);

        Showtime saved = showtimeRepository.save(updated);

        return ResponseEntity.ok(saved);
    }

    // DELETE soft cancellation
    @DeleteMapping("/{id}")
    public synchronized ResponseEntity<Void> cancelShowtime(
            @PathVariable Long id) {

        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Showtime not found"));

        showtime.setStatus("CANCELLED");
        showtimeRepository.save(showtime);

        return ResponseEntity.noContent().build();
    }

    // Build a validated showtime for POST or PUT
    private Showtime buildShowtime(
            Map<String, Object> data,
            Showtime existing) {

        Showtime result = new Showtime();

        if (existing != null) {
            result.setId(existing.getId());
        }

        Object movieValue = data.containsKey("movieId")
                ? data.get("movieId")
                : existing == null ? null : existing.getMovieId();

        Object hallValue = data.containsKey("hallId")
                ? data.get("hallId")
                : existing == null ? null : existing.getHallId();

        Object startValue = data.containsKey("startTime")
                ? data.get("startTime")
                : existing == null ? null : existing.getStartTime();

        Object endValue = data.containsKey("endTime")
                ? data.get("endTime")
                : existing == null ? null : existing.getEndTime();

        Object priceValue = data.containsKey("ticketPrice")
                ? data.get("ticketPrice")
                : existing == null ? null : existing.getTicketPrice();

        Long movieId = positiveId(movieValue, "movieId");
        Long hallId = positiveId(hallValue, "hallId");

        LocalDateTime start =
                parseDateTime(startValue, "startTime");

        LocalDateTime end =
                parseDateTime(endValue, "endTime");

        BigDecimal price = parsePrice(priceValue);

        if (!start.isBefore(end)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "endTime must be later than startTime");
        }

        // Check Movie Catalog
        validateMovieAvailability(movieId);

        // Check for overlapping screenings
        validateShowtimeSchedule(
                hallId, start, end,
                existing == null ? null : existing.getId());

        result.setMovieId(movieId);
        result.setHallId(hallId);
        result.setStartTime(start);
        result.setEndTime(end);
        result.setTicketPrice(price);
        result.setStatus("SCHEDULED");

        return result;
    }

    // Validate IDs
    private Long positiveId(Object value, String fieldName) {

        if (!(value instanceof Number)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must be a positive whole number");
        }

        try {
            long id = new BigDecimal(
                    value.toString()).longValueExact();

            if (id <= 0) {
                throw new NumberFormatException();
            }

            return id;

        } catch (NumberFormatException |
                 ArithmeticException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must be a positive whole number");
        }
    }

    // Validate date and time
    private LocalDateTime parseDateTime(
            Object value, String fieldName) {

        if (value instanceof LocalDateTime time) {
            return time;
        }

        if (!(value instanceof String text)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " is required");
        }

        try {
            return LocalDateTime.parse(text);

        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " has an invalid date/time format");
        }
    }

    // Validate ticket price
    private BigDecimal parsePrice(Object value) {

        if (!(value instanceof Number)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ticketPrice must be a number");
        }

        try {
            BigDecimal price =
                    new BigDecimal(value.toString());

            if (price.signum() < 0
                    || price.scale() > 2
                    || price.precision() - price.scale() > 8) {
                throw new NumberFormatException();
            }

            return price;

        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ticketPrice must be nonnegative with "
                    + "at most 2 decimal places");
        }
    }

    // Check Movie Catalog availability
    private void validateMovieAvailability(Long movieId) {

        try {
            Boolean available = restClient.get()
                    .uri(movieCatalogBaseUrl
                            + "/api/movies/{id}/availability",
                            movieId)
                    .retrieve()
                    .body(Boolean.class);

            if (!Boolean.TRUE.equals(available)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Movie is not active");
            }

        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Movie does not exist", e);

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Movie Catalog is unavailable", e);
        }
    }

    // Check scheduling conflicts using MySQL data
    private void validateShowtimeSchedule(
            Long hallId,
            LocalDateTime newStart,
            LocalDateTime newEnd,
            Long excludeId) {

        List<Showtime> existingShowtimes =
                showtimeRepository.findByHallId(hallId);

        for (Showtime existing : existingShowtimes) {

            // Cancelled screenings don't block the hall
            if ("CANCELLED".equals(existing.getStatus())) {
                continue;
            }

            // Exclude the record being updated
            if (excludeId != null
                    && excludeId.equals(existing.getId())) {
                continue;
            }

            boolean overlapping =
                    newStart.isBefore(existing.getEndTime())
                    && newEnd.isAfter(existing.getStartTime());

            if (overlapping) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Showtime overlaps with another "
                        + "screening in this hall");
            }
        }
    }
}
