package com.cinema.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

public class Movie {
    private String movieId;
    private String movieName;
    private int duration;
    private String type;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date releaseDate;
    private String director;
    private String description;

    public Movie() {}

    public Movie(String movieId, String movieName, int duration, String type, Date releaseDate, String director, String description) {
        this.movieId = movieId;
        this.movieName = movieName;
        this.duration = duration;
        this.type = type;
        this.releaseDate = releaseDate;
        this.director = director;
        this.description = description;
    }

    // 务必补全所有 7 个字段的 Getter 和 Setter
    public String getMovieId() { return movieId; }
    public void setMovieId(String movieId) { this.movieId = movieId; }
    public String getMovieName() { return movieName; }
    public void setMovieName(String movieName) { this.movieName = movieName; }
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Date getReleaseDate() { return releaseDate; }
    public void setReleaseDate(Date releaseDate) { this.releaseDate = releaseDate; }
    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}