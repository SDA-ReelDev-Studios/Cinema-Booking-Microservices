
package com.reeldev.moviecatalogue.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.reeldev.moviecatalogue.model.Movie;
import com.reeldev.moviecatalogue.service.MovieService;

@RestController
@RequestMapping("/api/movies")
@CrossOrigin(origins = {"http://localhost:5500", "http://127.0.0.1:5500"})
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    // Get all movies
    @GetMapping
    public List<Movie> getMovies() {
        return movieService.getMovies();
    }

    // Get movie by ID
    @GetMapping("/{movieId}")
    public ResponseEntity<Movie> getMovieById(
            @PathVariable Long movieId) {

        Movie movie = movieService.getMovieById(movieId);

        if (movie == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(movie);
    }

    // Add a new movie
    @PostMapping
    public ResponseEntity<Movie> addMovie(
            @RequestBody Movie movie) {

        Movie newMovie = movieService.addMovie(movie);

        return ResponseEntity.ok(newMovie);
    }

    // Update an existing movie
    @PutMapping("/{movieId}")
    public ResponseEntity<Movie> updateMovie(
            @PathVariable Long movieId,
            @RequestBody Movie updatedMovie) {

        Movie movie = movieService.updateMovie(
                movieId, updatedMovie);

        if (movie == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(movie);
    }

    // Delete movie
    @DeleteMapping("/{movieId}")
    public ResponseEntity<Void> deleteMovie(
            @PathVariable Long movieId) {

        boolean deleted = movieService.deleteMovie(movieId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // Search movies by title
    @GetMapping("/search")
    public List<Movie> searchMovies(
            @RequestParam String title) {

        return movieService.searchMovies(title);
    }

    // Filter movies by genre
    @GetMapping("/genre")
    public List<Movie> filterMoviesByGenre(
            @RequestParam String genre) {

        return movieService.filterMoviesByGenre(genre);
    }

    // Filter movies by status
    @GetMapping("/status")
    public List<Movie> filterMoviesByStatus(
            @RequestParam String status) {

        return movieService.filterMoviesByStatus(status);
    }
    // Check whether a movie is available for showtime scheduling
    @GetMapping("/{movieId}/availability")
    public ResponseEntity<Boolean> checkMovieAvailability(
            @PathVariable Long movieId) {

        Movie movie = movieService.getMovieById(movieId);

        if (movie == null) {
            return ResponseEntity.notFound().build();
        }

        boolean available =
                movieService.isMovieAvailableForShowtime(movieId);

        return ResponseEntity.ok(available);
    }
    // Handle validation errors
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(
            IllegalArgumentException exception) {

        return ResponseEntity.badRequest()
                .body(exception.getMessage());
    }
}
