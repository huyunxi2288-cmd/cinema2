package com.cinema.dao;

import com.cinema.dto.Seat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class SeatDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 获取指定场次的座位布局 - 已对齐数据库真实列名
     */
    public List<Seat> getSeatsBySession(String sessionId) {
        // 确保表名和列名与 image_d3f893.png 完美匹配
        String sql = "SELECT * FROM dbo.座位状态表 WHERE 场次编号 = ?";

        return jdbcTemplate.query(sql, new Object[]{sessionId}, (rs, rowNum) ->
                new Seat(
                        rs.getString("场次编号"),
                        rs.getString("座位号"),
                        // 修正点：根据日志和截图，这里必须写“座位状态”而不是“状态”
                        rs.getString("座位状态")
                )
        );
    }

    /**
     * 更新座位状态
     */
    public void updateSeatStatus(String sessionId, String seatNumber, String status) {
        // 同样修正更新语句中的列名
        String sql = "UPDATE dbo.座位状态表 SET 座位状态 = ? WHERE 场次编号 = ? AND 座位号 = ?";
        jdbcTemplate.update(sql, status, sessionId, seatNumber);
    }
}