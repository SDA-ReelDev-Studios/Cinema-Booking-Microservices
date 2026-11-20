
package com.reeldev.moviecatalogue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.reeldev.moviecatalogue.model.Movie;
import com.reeldev.moviecatalogue.repository.MovieRepository;
import com.reeldev.moviecatalogue.service.MovieService;

public class MovieServiceTest {

    private MovieService movieService;
    private MovieRepository movieRepository;
    private List<Movie> movies;

    @BeforeEach
    void setUp() {

        movieRepository = mock(MovieRepository.class);
        movieService = new MovieService(movieRepository);

        movies = new ArrayList<>();

        movies.add(new Movie(
            1L,
            "Avatar",
            "Science Fiction",
            "PG-13",
            "https://example.com/posters/avatar.jpg",
            192,
            "English",
            LocalDate.of(2022, 12, 16),
            "A science fiction adventure movie.",
            "ACTIVE"
        ));

        // Simulate database operations
        when(movieRepository.findAll()).thenAnswer(
            invocation -> new ArrayList<>(movies)
        );

        when(movieRepository.findById(any())).thenAnswer(
            invocation -> {
                Long id = invocation.getArgument(0);

                return movies.stream()
                    .filter(movie -> movie.getMovieId().equals(id))
                    .findFirst();
            }
        );

        when(movieRepository.existsById(any())).thenAnswer(
            invocation -> {
                Long id = invocation.getArgument(0);

                return movies.stream()
                    .anyMatch(movie ->
                        movie.getMovieId().equals(id));
            }
        );

        when(movieRepository.save(any(Movie.class))).thenAnswer(
            invocation -> {
                Movie movie = invocation.getArgument(0);

                movies.removeIf(existing ->
                    existing.getMovieId().equals(movie.getMovieId()));

                movies.add(movie);

                return movie;
            }
        );

        doAnswer(invocation -> {
            Long id = invocation.getArgument(0);

            movies.removeIf(movie ->
                movie.getMovieId().equals(id));

            return null;
        }).when(movieRepository).deleteById(any());
    }

    @Test
    void testGetMovieById() {

        Movie movie = movieService.getMovieById(1L);

        assertNotNull(movie);
        assertEquals("Avatar", movie.getTitle());
        assertEquals("Science Fiction", movie.getGenre());
    }

    @Test
    void testAddMovie() {

        Movie newMovie = new Movie(
            2L,
            "Titanic",
            "Romance",
            "PG-13",
            "https://example.com/posters/titanic.jpg",
            195,
            "English",
            LocalDate.of(1997, 12, 19),
            "A romantic drama movie.",
            "ACTIVE"
        );

        Movie addedMovie = movieService.addMovie(newMovie);

        assertNotNull(addedMovie);
        assertEquals("Titanic", addedMovie.getTitle());
        assertEquals(2, movieService.getMovies().size());
    }

    @Test
    void testUpdateMovie() {

        Movie updatedMovie = new Movie(
            1L,
            "Avatar Updated",
            "Science Fiction",
            "PG-13",
            "https://example.com/posters/avatar.jpg",
            200,
            "English",
            LocalDate.of(2022, 12, 16),
            "Updated movie description.",
            "ACTIVE"
        );

        Movie result = movieService.updateMovie(1L, updatedMovie);

        assertNotNull(result);
        assertEquals("Avatar Updated", result.getTitle());
        assertEquals(200, result.getDuration());
        assertEquals(
            "Updated movie description.",
            result.getDescription()
        );
    }

    @Test
    void testDeleteMovie() {

        boolean deleted = movieService.deleteMovie(1L);

        assertTrue(deleted);
        assertNull(movieService.getMovieById(1L));
        assertEquals(0, movieService.getMovies().size());
    }

    @Test
    void testSearchMovies() {

        List<Movie> results = movieService.searchMovies("avatar");

        assertEquals(1, results.size());
        assertEquals("Avatar", results.get(0).getTitle());
    }

    @Test
    void testFilterMoviesByGenre() {

        List<Movie> results =
            movieService.filterMoviesByGenre("science fiction");

        assertEquals(1, results.size());
        assertEquals("Avatar", results.get(0).getTitle());
        assertEquals("Science Fiction", results.get(0).getGenre());
    }

    @Test
    void testFilterMoviesByStatus() {

        List<Movie> results =
            movieService.filterMoviesByStatus("active");

        assertEquals(1, results.size());
        assertEquals("Avatar", results.get(0).getTitle());
        assertEquals("ACTIVE", results.get(0).getStatus());
    }

    @Test
    void testAddMovieWithEmptyTitle() {

        Movie invalidMovie = new Movie(
            2L,
            "",
            "Action",
            "PG-13",
            "https://example.com/posters/test.jpg",
            120,
            "English",
            LocalDate.of(2026, 11, 19),
            "A test movie.",
            "ACTIVE"
        );

        IllegalArgumentException exception =
            assertThrows(
                IllegalArgumentException.class,
                () -> movieService.addMovie(invalidMovie)
            );

        assertEquals(
            "Movie title cannot be empty",
            exception.getMessage()
        );

        assertEquals(1, movieService.getMovies().size());
    }

    @Test
    void testAddMovieWithDuplicateId() {

        Movie duplicateMovie = new Movie(
            1L,
            "Titanic",
            "Romance",
            "PG-13",
            "https://example.com/posters/titanic.jpg",
            195,
            "English",
            LocalDate.of(1997, 12, 19),
            "A romantic drama movie.",
            "ACTIVE"
        );

        IllegalArgumentException exception =
            assertThrows(
                IllegalArgumentException.class,
                () -> movieService.addMovie(duplicateMovie)
            );

        assertEquals(
            "Movie ID already exists",
            exception.getMessage()
        );

        assertEquals(1, movieService.getMovies().size());
    }

    @Test
    void testAddMovieWithInvalidDuration() {

        Movie invalidMovie = new Movie(
            2L,
            "Titanic",
            "Romance",
            "PG-13",
            "https://example.com/posters/titanic.jpg",
            0,
            "English",
            LocalDate.of(1997, 12, 19),
            "A romantic drama movie.",
            "ACTIVE"
        );

        IllegalArgumentException exception =
            assertThrows(
                IllegalArgumentException.class,
                () -> movieService.addMovie(invalidMovie)
            );

        assertEquals(
            "Movie duration must be greater than 0",
            exception.getMessage()
        );

        assertEquals(1, movieService.getMovies().size());
    }

    @Test
    void testAddMovieWithInvalidStatus() {

        Movie invalidMovie = new Movie(
            2L,
            "Titanic",
            "Romance",
            "PG-13",
            "https://example.com/posters/titanic.jpg",
            195,
            "English",
            LocalDate.of(1997, 12, 19),
            "A romantic drama movie.",
            "PENDING"
        );

        IllegalArgumentException exception =
            assertThrows(
                IllegalArgumentException.class,
                () -> movieService.addMovie(invalidMovie)
            );

        assertEquals(
            "Movie status must be ACTIVE or INACTIVE",
            exception.getMessage()
        );

        assertEquals(1, movieService.getMovies().size());
    }

    @Test
    void testUpdateMovieWithInvalidTitle() {

        Movie invalidMovie = new Movie(
            1L,
            "",
            "Science Fiction",
            "PG-13",
            "https://example.com/posters/avatar.jpg",
            192,
            "English",
            LocalDate.of(2022, 12, 16),
            "A science fiction adventure movie.",
            "ACTIVE"
        );

        IllegalArgumentException exception =
            assertThrows(
                IllegalArgumentException.class,
                () -> movieService.updateMovie(1L, invalidMovie)
            );

        assertEquals(
            "Movie title cannot be empty",
            exception.getMessage()
        );

        Movie originalMovie = movieService.getMovieById(1L);

        assertNotNull(originalMovie);
        assertEquals("Avatar", originalMovie.getTitle());
    }

    @Test
    void testUpdateMovieNotFound() {

        Movie updatedMovie = new Movie(
            999L,
            "Titanic",
            "Romance",
            "PG-13",
            "https://example.com/posters/titanic.jpg",
            195,
            "English",
            LocalDate.of(1997, 12, 19),
            "A romantic drama movie.",
            "ACTIVE"
        );

        Movie result = movieService.updateMovie(999L, updatedMovie);

        assertNull(result);
        assertEquals(1, movieService.getMovies().size());
    }

    @Test
    void testDeleteMovieNotFound() {

        boolean deleted = movieService.deleteMovie(999L);

        assertFalse(deleted);
        assertEquals(1, movieService.getMovies().size());
        assertNotNull(movieService.getMovieById(1L));
    }
        // Test 15: ACTIVE movie can be scheduled
    @Test
    void testActiveMovieAvailableForShowtime() {

        boolean available =
            movieService.isMovieAvailableForShowtime(1L);

        assertTrue(available);
    }

    // Test 16: INACTIVE movie cannot be scheduled
    @Test
    void testInactiveMovieNotAvailableForShowtime() {

        Movie movie = movieService.getMovieById(1L);
        movie.setStatus("INACTIVE");

        boolean available =
            movieService.isMovieAvailableForShowtime(1L);

        assertFalse(available);
    }

    // Test 17: Nonexistent movie cannot be scheduled
    @Test
    void testNonexistentMovieNotAvailableForShowtime() {

        boolean available =
            movieService.isMovieAvailableForShowtime(999L);

        assertFalse(available);
    }
}
