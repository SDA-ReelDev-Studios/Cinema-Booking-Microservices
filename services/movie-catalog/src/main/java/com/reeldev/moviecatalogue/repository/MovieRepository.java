package com.reeldev.moviecatalogue.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.reeldev.moviecatalogue.model.Movie;

public interface MovieRepository extends JpaRepository<Movie, Long> {

}
