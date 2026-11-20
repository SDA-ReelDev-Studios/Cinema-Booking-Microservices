
package com.reeldev.moviecatalogue.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.reeldev.moviecatalogue.model.Movie;
import com.reeldev.moviecatalogue.repository.MovieRepository;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    // Constructor injection
    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    // Get all movies
    public List<Movie> getMovies() {
        return movieRepository.findAll();
    }

    // Add a new movie
    public Movie addMovie(Movie movie) {

        validateMovie(movie);

        if (movie.getMovieId() == null) {
            throw new IllegalArgumentException(
                "Movie ID cannot be empty"
            );
        }

        if (movieRepository.existsById(movie.getMovieId())) {
            throw new IllegalArgumentException(
                "Movie ID already exists"
            );
        }

        return movieRepository.save(movie);
    }

    // Get movie by ID
    public Movie getMovieById(Long movieId) {
        return movieRepository.findById(movieId).orElse(null);
    }

    // Update an existing movie
    public Movie updateMovie(Long movieId, Movie updatedMovie) {

        Movie existingMovie = getMovieById(movieId);

        if (existingMovie == null) {
            return null;
        }

        validateMovie(updatedMovie);

        existingMovie.setTitle(updatedMovie.getTitle());
        existingMovie.setGenre(updatedMovie.getGenre());
        existingMovie.setAgeRating(updatedMovie.getAgeRating());
        existingMovie.setPosterUrl(updatedMovie.getPosterUrl());
        existingMovie.setDuration(updatedMovie.getDuration());
        existingMovie.setLanguage(updatedMovie.getLanguage());
        existingMovie.setReleaseDate(updatedMovie.getReleaseDate());
        existingMovie.setDescription(updatedMovie.getDescription());
        existingMovie.setStatus(updatedMovie.getStatus());

        return movieRepository.save(existingMovie);
    }

    // Delete movie
    public boolean deleteMovie(Long movieId) {

        if (!movieRepository.existsById(movieId)) {
            return false;
        }

        movieRepository.deleteById(movieId);
        return true;
    }

    // Search movies by title
    public List<Movie> searchMovies(String title) {
        return movieRepository.findAll().stream()
                .filter(movie ->
                    movie.getTitle() != null &&
                    movie.getTitle().toLowerCase()
                        .contains(title.toLowerCase()))
                .toList();
    }

    // Filter movies by genre
    public List<Movie> filterMoviesByGenre(String genre) {
        return movieRepository.findAll().stream()
                .filter(movie ->
                    movie.getGenre() != null &&
                    movie.getGenre().equalsIgnoreCase(genre))
                .toList();
    }

    // Filter movies by status
    public List<Movie> filterMoviesByStatus(String status) {
        return movieRepository.findAll().stream()
                .filter(movie ->
                    movie.getStatus() != null &&
                    movie.getStatus().equalsIgnoreCase(status))
                .toList();
    }
    // Check whether a movie can be scheduled for a showtime
    public boolean isMovieAvailableForShowtime(Long movieId) {

        Movie movie = getMovieById(movieId);

        if (movie == null) {
            return false;
        }

        return "ACTIVE".equalsIgnoreCase(movie.getStatus());
    }
    // Reusable movie validation
    private void validateMovie(Movie movie) {

        if (movie.getTitle() == null ||
            movie.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                "Movie title cannot be empty"
            );
        }

        if (movie.getGenre() == null ||
            movie.getGenre().isBlank()) {
            throw new IllegalArgumentException(
                "Movie genre cannot be empty"
            );
        }

        if (movie.getLanguage() == null ||
            movie.getLanguage().isBlank()) {
            throw new IllegalArgumentException(
                "Movie language cannot be empty"
            );
        }

        if (movie.getAgeRating() == null ||
            movie.getAgeRating().isBlank()) {
            throw new IllegalArgumentException(
                "Movie age rating cannot be empty"
            );
        }

        if (movie.getPosterUrl() == null ||
            movie.getPosterUrl().isBlank()) {
            throw new IllegalArgumentException(
                "Movie poster URL cannot be empty"
            );
        }

        if (movie.getReleaseDate() == null) {
            throw new IllegalArgumentException(
                "Movie release date cannot be empty"
            );
        }

        if (movie.getDescription() == null ||
            movie.getDescription().isBlank()) {
            throw new IllegalArgumentException(
                "Movie description cannot be empty"
            );
        }

        if (movie.getDuration() == null ||
            movie.getDuration() <= 0) {
            throw new IllegalArgumentException(
                "Movie duration must be greater than 0"
            );
        }

        if (movie.getStatus() == null ||
            (!movie.getStatus().equalsIgnoreCase("ACTIVE") &&
             !movie.getStatus().equalsIgnoreCase("INACTIVE"))) {
            throw new IllegalArgumentException(
                "Movie status must be ACTIVE or INACTIVE"
            );
        }
    }
}
