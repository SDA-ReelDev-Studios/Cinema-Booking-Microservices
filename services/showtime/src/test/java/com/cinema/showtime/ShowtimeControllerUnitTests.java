package com.cinema.showtime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.test.util.ReflectionTestUtils;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

class ShowtimeControllerUnitTests {

    private ShowtimeRepository repository;
    private ShowtimeController controller;
    private HttpServer fakeMovieCatalog;

    private Showtime sample;

    @BeforeEach
    void setUp() throws IOException {

        repository = mock(ShowtimeRepository.class);
        controller = new ShowtimeController(repository);

        fakeMovieCatalog = HttpServer.create(
            new InetSocketAddress("127.0.0.1", 0),
            0
        );

        fakeMovieCatalog.createContext(
            "/api/movies/1/availability",
            exchange -> {
                byte[] response =
                    "true".getBytes(StandardCharsets.UTF_8);

                    exchange.getResponseHeaders().set(
                        "Content-Type", "application/json"
                    );

                    exchange.sendResponseHeaders(
                        200, response.length
                    );

                    try (var output = exchange.getResponseBody()) {
                        output.write(response);
                    }
            }
        );

        fakeMovieCatalog.start();

        String fakeUrl = "http://127.0.0.1:"
            + fakeMovieCatalog.getAddress().getPort();

        ReflectionTestUtils.setField(
            controller,
            "movieCatalogBaseUrl",
            fakeUrl
        );

        // Create sample showtime for all tests
         sample = new Showtime();

            sample.setId(1L);
            sample.setMovieId(1L);
            sample.setHallId(3L);

            sample.setStartTime(
                LocalDateTime.parse("2026-12-15T14:00:00")
            );

            sample.setEndTime(
            LocalDateTime.parse("2026-12-15T16:30:00")
            );

            sample.setTicketPrice(
                new BigDecimal("18.00")
            );

            sample.setStatus("SCHEDULED");

    }

    // TEST 1: GET all showtimes
    @Test
    void getAllShowtimesReturnsRecords() {

        when(repository.findAll())
            .thenReturn(List.of(sample));

        List<Showtime> result =
            controller.getAllShowtimes();

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("SCHEDULED",
                     result.get(0).getStatus());
    }

    // TEST 2: GET showtime by ID
    @Test
    void getShowtimeByIdReturnsCorrectRecord() {

        when(repository.findById(1L))
            .thenReturn(Optional.of(sample));

        ResponseEntity<Showtime> response =
            controller.getShowtimeById(1L);

        assertEquals(HttpStatus.OK,
                     response.getStatusCode());

        assertNotNull(response.getBody());
        assertEquals(3L,
                     response.getBody().getHallId());
    }

    // TEST 3: DELETE performs soft cancellation
    @Test
    void cancelShowtimeChangesStatus() {

        when(repository.findById(1L))
            .thenReturn(Optional.of(sample));

        ResponseEntity<Void> response =
            controller.cancelShowtime(1L);

        assertEquals(HttpStatus.NO_CONTENT,
                     response.getStatusCode());

        assertEquals("CANCELLED",
                     sample.getStatus());

        verify(repository).save(sample);

        // Verify it was NOT permanently deleted
        verify(repository, never())
            .deleteById(anyLong());
    }

    // TEST 4: Cannot update cancelled showtime
    @Test
    void updateCancelledShowtimeReturnsConflict() {

        sample.setStatus("CANCELLED");

        when(repository.findById(1L))
            .thenReturn(Optional.of(sample));

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> controller.updateShowtime(
                    1L,
                    Map.of("ticketPrice", 25.00)
                )
            );

        assertEquals(HttpStatus.CONFLICT,
                     exception.getStatusCode());

        // Rejected updates must not be saved
        verify(repository, never())
            .save(any(Showtime.class));
    }

    // TEST 5: Reject zero or negative ticket prices
    @Test
    void createShowtimeRejectsInvalidTicketPrice() {

        Map<String, Object> data = Map.of(
            "movieId", 1,
            "hallId", 3,
            "startTime", "2026-12-30T14:00:00",
            "endTime", "2026-12-30T16:30:00",
            "ticketPrice", -10.00
        );

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> controller.createShowtime(data)
            );

        assertEquals(
            HttpStatus.BAD_REQUEST,
            exception.getStatusCode()
        );

        verify(repository, never())
            .save(any(Showtime.class));
    }

    // TEST 6: Reject end time before start time
    @Test
    void createShowtimeRejectsInvalidTimeRange() {

        Map<String, Object> data = Map.of(
            "movieId", 1,
            "hallId", 3,
            "startTime", "2026-12-30T18:00:00",
            "endTime", "2026-12-30T16:00:00",
            "ticketPrice", 18.00
        );

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> controller.createShowtime(data)
            );

        assertEquals(
            HttpStatus.BAD_REQUEST,
            exception.getStatusCode()
        );

        verify(repository, never())
            .save(any(Showtime.class));
    }

    // TEST 7: Reject a PUT that overlaps another showtime
    @Test
    void updateShowtimeRejectsOverlappingSchedule() {

        // Showtime ID 1: existing screening in Hall 3
        sample.setHallId(3L);
        sample.setStartTime(
            LocalDateTime.parse("2026-12-15T14:00:00")
        );
        sample.setEndTime(
            LocalDateTime.parse("2026-12-15T16:30:00")
        );

        // Showtime ID 2: screening we want to update
        Showtime another = new Showtime();
        another.setId(2L);
        another.setMovieId(1L);
        another.setHallId(4L);
        another.setStartTime(
            LocalDateTime.parse("2026-12-16T14:00:00")
        );
        another.setEndTime(
            LocalDateTime.parse("2026-12-16T16:30:00")
        );
        another.setTicketPrice(new BigDecimal("18.00"));
        another.setStatus("SCHEDULED");

        when(repository.findById(2L))
            .thenReturn(Optional.of(another));

        when(repository.findByHallId(3L))
            .thenReturn(List.of(sample));

        // Attempt to move ID 2 into Hall 3,
        // overlapping ID 1 from 15:00 to 16:00
        Map<String, Object> data = Map.of(
            "hallId", 3,
            "startTime", "2026-12-15T15:00:00",
            "endTime", "2026-12-15T16:00:00"
        );

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> controller.updateShowtime(2L, data)
            );

        assertEquals(
            HttpStatus.CONFLICT,
            exception.getStatusCode()
        );

        // A rejected update must never be saved
        verify(repository, never())
            .save(any(Showtime.class));
    }

    // TEST 8: Reject a PUT when the new time
    // overlaps an existing scheduled screening
    @Test
    void updateShowtimeRejectsPartialOverlap() {

        when(repository.findById(1L))
            .thenReturn(Optional.of(sample));

        Showtime occupied = new Showtime();
        occupied.setId(3L);
        occupied.setHallId(3L);
        occupied.setStartTime(
            LocalDateTime.parse("2026-12-15T16:00:00")
        );
        occupied.setEndTime(
            LocalDateTime.parse("2026-12-15T18:00:00")
        );
        occupied.setStatus("SCHEDULED");

        when(repository.findByHallId(3L))
            .thenReturn(List.of(sample, occupied));

        // Extend ID 1's end time to 17:00.
        // This overlaps ID 3 from 16:00 to 17:00.
        Map<String, Object> data = Map.of(
            "endTime", "2026-12-15T17:00:00"
        );

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> controller.updateShowtime(1L, data)
            );

        assertEquals(
            HttpStatus.CONFLICT,
            exception.getStatusCode()
        );

        verify(repository, never())
            .save(any(Showtime.class));
    }
    @AfterEach
    void tearDown() {
        if (fakeMovieCatalog != null) {
            fakeMovieCatalog.stop(0);
        }
    }

    // TEST 9: Reject updates to nonexistent showtimes
    @Test
    void updateShowtimeNotFound() {

        when(repository.findById(999L))
            .thenReturn(Optional.empty());

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> controller.updateShowtime(
                    999L,
                    Map.of("ticketPrice", 25.00)
                )
            );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );

        verify(repository, never())
            .save(any(Showtime.class));
    }

    // TEST 10: Reject cancellation of nonexistent showtimes
    @Test
    void cancelShowtimeNotFound() {

        when(repository.findById(999L))
            .thenReturn(Optional.empty());

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> controller.cancelShowtime(999L)
            );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );

        verify(repository, never())
            .save(any(Showtime.class));
    }

    // TEST 11: Cancelled showtimes do not block a hall
    @Test
    void createShowtimeAllowsCancelledSlot() {

        // An existing, cancelled screening
        sample.setStatus("CANCELLED");

        when(repository.findByHallId(3L))
            .thenReturn(List.of(sample));

        // Simulate MySQL returning the new record
        when(repository.save(any(Showtime.class)))
            .thenAnswer(invocation -> {
                Showtime saved = invocation.getArgument(0);
                saved.setId(2L);
                return saved;
            });

        // New screening uses exactly the same slot
        Map<String, Object> data = Map.of(
            "movieId", 1,
            "hallId", 3,
            "startTime", "2026-12-15T14:00:00",
            "endTime", "2026-12-15T16:30:00",
            "ticketPrice", 18.00
        );

        ResponseEntity<Showtime> response =
            controller.createShowtime(data);

        assertEquals(
            HttpStatus.CREATED,
            response.getStatusCode()
        );

        assertNotNull(response.getBody());
        assertEquals(
            "SCHEDULED",
            response.getBody().getStatus()
        );

        assertEquals(
            2L,
            response.getBody().getId()
        );

        verify(repository).save(any(Showtime.class));
    }

    // TEST 12: Allow simultaneous screenings in different halls
    @Test
    void createShowtimeAllowsDifferentHallSameTime() {

        // Existing scheduled screening in Hall 3
        sample.setStatus("SCHEDULED");
        sample.setHallId(3L);

        when(repository.findByHallId(3L))
            .thenReturn(List.of(sample));

        // Hall 4 has no scheduled showtimes
        when(repository.findByHallId(4L))
            .thenReturn(List.of());

        // Simulate saving the new screening
        when(repository.save(any(Showtime.class)))
            .thenAnswer(invocation -> {
                Showtime saved = invocation.getArgument(0);
                saved.setId(2L);
                return saved;
            });

        // Create a screening in Hall 4
        // at the same time as the Hall 3 screening
        Map<String, Object> data = Map.of(
            "movieId", 1,
            "hallId", 4,
            "startTime", "2026-12-15T14:00:00",
            "endTime", "2026-12-15T16:30:00",
            "ticketPrice", 18.00
        );

        ResponseEntity<Showtime> response =
            controller.createShowtime(data);

        assertEquals(
            HttpStatus.CREATED,
            response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
            4L,
            response.getBody().getHallId()
        );

        assertEquals(
            "SCHEDULED",
            response.getBody().getStatus()
        );

        // Confirm the new showtime was saved
        verify(repository).findByHallId(4L);
        verify(repository).save(any(Showtime.class));
    }
}