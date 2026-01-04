package com.cinema.controller;

import com.cinema.dto.Movie;
import com.cinema.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/movie")
public class MovieController {
    @Autowired
    private MovieService movieService;

    @GetMapping("/list")
    public List<Movie> list(@RequestParam int pageNum, @RequestParam int pageSize) {
        return movieService.getMovies(pageNum, pageSize);
    }

    @PostMapping("/add")
    public String add(@RequestBody Movie movie) {
        movieService.addMovie(movie);
        return "success";
    }

    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable String id) {
        movieService.deleteMovie(id);
        return "success";
    }
}