package com.cinema.service;

import com.cinema.dao.MovieDao;
import com.cinema.dto.Movie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MovieService {
    @Autowired
    private MovieDao movieDao;

    public List<Movie> getMovies(int pageNum, int pageSize) {
        return movieDao.getMovies((pageNum - 1) * pageSize, pageSize);
    }

    public Movie getMovieById(String movieId) {
        return movieDao.getMovieById(movieId);
    }

    public void addMovie(Movie movie) {
        movieDao.addMovie(movie);
    }

    public void updateMovie(String movieId, Movie movie) {
        movieDao.updateMovie(movieId, movie);
    }

    public void deleteMovie(String id) {
        movieDao.deleteMovie(id);
    }
}