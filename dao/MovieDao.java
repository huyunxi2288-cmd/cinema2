package com.cinema.dao;

import com.cinema.dto.Movie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class MovieDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Movie> getMovies(int offset, int pageSize) {
        String sql = "SELECT * FROM dbo.电影表 ORDER BY 电影编号 OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new Movie(
                rs.getString("电影编号"), rs.getString("电影名称"), rs.getInt("时长"),
                rs.getString("类型"), rs.getDate("上映日期"), rs.getString("导演"), rs.getString("简介")
        ), offset, pageSize);
    }

    public Movie getMovieById(String movieId) {
        String sql = "SELECT * FROM dbo.电影表 WHERE 电影编号 = ?";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new Movie(
                rs.getString("电影编号"), rs.getString("电影名称"), rs.getInt("时长"),
                rs.getString("类型"), rs.getDate("上映日期"), rs.getString("导演"), rs.getString("简介")
        ), movieId);
    }

    public void addMovie(Movie m) {
        String sql = "INSERT INTO dbo.电影表 (电影编号, 电影名称, 时长, 类型, 上映日期, 导演, 简介) VALUES (?,?,?,?,?,?,?)";
        jdbcTemplate.update(sql, m.getMovieId(), m.getMovieName(), m.getDuration(), m.getType(), m.getReleaseDate(), m.getDirector(), m.getDescription());
    }

    // 必须补全这个方法
    public void updateMovie(String id, Movie m) {
        String sql = "UPDATE dbo.电影表 SET 电影名称=?, 时长=?, 类型=?, 上映日期=?, 导演=?, 简介=? WHERE 电影编号=?";
        jdbcTemplate.update(sql, m.getMovieName(), m.getDuration(), m.getType(), m.getReleaseDate(), m.getDirector(), m.getDescription(), id);
    }

    // 必须补全这个方法
    public void deleteMovie(String id) {
        jdbcTemplate.update("DELETE FROM dbo.电影表 WHERE 电影编号 = ?", id);
    }
}