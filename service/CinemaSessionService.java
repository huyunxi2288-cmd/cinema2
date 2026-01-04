package com.cinema.service;

import com.cinema.dao.CinemaSessionDao;
import com.cinema.dto.CinemaSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class CinemaSessionService {

    @Autowired
    private CinemaSessionDao cinemaSessionDao;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 获取排片列表（用于表格回显）
     */
    public List<Map<String, Object>> getSessionsForTable(int pageNum, int pageSize) {
        return cinemaSessionDao.getCinemaSessionsWithNames((pageNum - 1) * pageSize, pageSize);
    }

    /**
     * 【核心功能】添加场次：包含营业时间硬校验与冲突检测存储过程调用
     */
    @Transactional(rollbackFor = Exception.class)
    public String addCinemaSession(CinemaSession session) {
        // 1. 确保时间格式正确（必须包含秒数，如 2025-12-31 20:35:00）
        String formattedTime = session.getShowTime().replace("T", " ");
        if (formattedTime.length() == 16) formattedTime += ":00";

        SimpleJdbcCall jdbcCall = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("usp_场次信息生成处理");

        MapSqlParameterSource in = new MapSqlParameterSource()
                .addValue("电影编号", session.getMovieId())
                .addValue("影厅编号", session.getCinemaHallId().trim())
                .addValue("放映时间", formattedTime)
                .addValue("价格", session.getPrice()); // 💡 确保键名与 SQL 参数名完全一致

        Map<String, Object> out = jdbcCall.execute(in);

        // 解析存储过程返回的 SELECT 结果
        List<Map<String, Object>> resultList = (List<Map<String, Object>>) out.get("#result-set-1");
        String msg = resultList.get(0).get("生成结果").toString();

        if (msg.contains("失败")) {
            throw new RuntimeException(msg); // 💡 抛出异常触发 Java 端的事务回滚
        }
        return msg;
    }

    /**
     * 删除场次：级联删除座位状态
     */
    @Transactional
    public void deleteCinemaSession(String sessionId) {
        jdbcTemplate.update("DELETE FROM dbo.座位状态表 WHERE 场次编号 = ?", sessionId);
        cinemaSessionDao.deleteCinemaSession(sessionId);
    }
}