package com.cinema.dao;

import com.cinema.dto.CinemaSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class CinemaSessionDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 【核心新增】多表联查：获取包含电影名和影厅名的场次列表，用于前端表格展示
     * 解决排片管理下方显示详细列表的需求
     */
    public List<Map<String, Object>> getCinemaSessionsWithNames(int offset, int pageSize) {
        String sql = "SELECT s.场次编号, m.电影名称, h.影厅名称, s.放映时间, s.价格 " +
                "FROM dbo.场次表 s " +
                "JOIN dbo.电影表 m ON s.电影编号 = m.电影编号 " +
                "JOIN dbo.影厅表 h ON s.影厅编号 = h.影厅编号 " +
                "ORDER BY s.放映时间 DESC " +
                "OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        return jdbcTemplate.queryForList(sql, offset, pageSize);
    }

    /**
     * 根据 ID 获取单个场次信息
     */
    public CinemaSession getCinemaSessionById(String sessionId) {
        String sql = "SELECT * FROM dbo.场次表 WHERE 场次编号 = ?";
        return jdbcTemplate.queryForObject(
                sql,
                new Object[]{sessionId},
                (rs, rowNum) -> new CinemaSession(
                        rs.getString("场次编号"),
                        rs.getString("电影编号"),
                        rs.getString("影厅编号"),
                        rs.getString("放映时间"),
                        rs.getDouble("价格")
                )
        );
    }

    /**
     * 添加场次信息
     */
    public void addCinemaSession(String sessionId, String movieId, String cinemaHallId, String showTime, double price) {
        String sql = "INSERT INTO dbo.场次表 (场次编号, 电影编号, 影厅编号, 放映时间, 价格) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, sessionId, movieId, cinemaHallId, showTime, price);
    }

    /**
     * 更新场次信息
     */
    public void updateCinemaSession(String sessionId, String movieId, String cinemaHallId, String showTime, double price) {
        String sql = "UPDATE dbo.场次表 SET 电影编号 = ?, 影厅编号 = ?, 放映时间 = ?, 价格 = ? WHERE 场次编号 = ?";
        jdbcTemplate.update(sql, movieId, cinemaHallId, showTime, price, sessionId);
    }

    /**
     * 删除场次信息
     */
    public void deleteCinemaSession(String sessionId) {
        String sql = "DELETE FROM dbo.场次表 WHERE 场次编号 = ?";
        jdbcTemplate.update(sql, sessionId);
    }

    /**
     * 原始的简单列表查询（如果其他业务需要用到纯 CinemaSession 对象列表）
     */
    public List<CinemaSession> getCinemaSessions(int offset, int pageSize) {
        String sql = "SELECT * FROM dbo.场次表 ORDER BY 放映时间 OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        return jdbcTemplate.query(
                sql,
                new Object[]{offset, pageSize},
                (rs, rowNum) -> new CinemaSession(
                        rs.getString("场次编号"),
                        rs.getString("电影编号"),
                        rs.getString("影厅编号"),
                        rs.getString("放映时间"),
                        rs.getDouble("价格")
                )
        );
    }
}