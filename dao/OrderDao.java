package com.cinema.dao; // 确保这里是 .dao 而不是 .service

import com.cinema.dto.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public class OrderDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 映射数据库字段
    private final RowMapper<Order> orderRowMapper = (rs, rowNum) -> new Order(
            rs.getString("订单编号"),
            rs.getString("订单时间"),
            rs.getDouble("总金额"),
            rs.getString("订单状态")
    );

    /**
     * 【修复版】购票事务：去掉了计算列“小计金额”
     */
    @Transactional
    public void createFullOrder(String orderId, String memberId, String sessionId, String[] seats, double totalPrice) {
        // 1. 插入订单主表
        String sqlOrder = "INSERT INTO dbo.订单表 (订单编号, 观众编号, 订单时间, 总金额, 订单状态) VALUES (?, ?, GETDATE(), ?, '已支付')";
        jdbcTemplate.update(sqlOrder, orderId, memberId, totalPrice);

        for (String seatNum : seats) {
            // 2. 插入订单明细表 - 移除了计算列 "小计金额"
            String detailId = "DET" + System.currentTimeMillis() + seatNum;
            double unitPrice = totalPrice / seats.length;
            String productId = sessionId + "_" + seatNum;

            String sqlDetail = "INSERT INTO dbo.订单明细表 (明细编号, 订单编号, 商品类型, 商品编号, 数量, 单价) VALUES (?, ?, '票务', ?, 1, ?)";
            jdbcTemplate.update(sqlDetail, detailId, orderId, productId, unitPrice);

            // 3. 更新座位状态
            String sqlSeat = "UPDATE dbo.座位状态表 SET 座位状态 = '占' WHERE 场次编号 = ? AND 座位号 = ?";
            jdbcTemplate.update(sqlSeat, sessionId, seatNum);
        }
    }

    // --- 补全 Service 层需要调用的所有方法 ---

    public List<Order> getOrdersByMemberId(String audienceId, int offset, int pageSize) {
        String sql = "SELECT * FROM dbo.订单表 WHERE 观众编号 = ? ORDER BY 订单时间 DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        return jdbcTemplate.query(sql, new Object[]{audienceId, offset, pageSize}, orderRowMapper);
    }

    public List<Order> getOrders(int offset, int pageSize) {
        String sql = "SELECT * FROM dbo.订单表 ORDER BY 订单时间 DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        return jdbcTemplate.query(sql, new Object[]{offset, pageSize}, orderRowMapper);
    }

    public Order getOrderById(String orderId) {
        String sql = "SELECT * FROM dbo.订单表 WHERE 订单编号 = ?";
        return jdbcTemplate.queryForObject(sql, new Object[]{orderId}, orderRowMapper);
    }

    public void addOrder(String orderId, String orderTime, double totalAmount, String orderStatus) {
        String sql = "INSERT INTO dbo.订单表 (订单编号, 订单时间, 总金额, 订单状态) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, orderId, orderTime, totalAmount, orderStatus);
    }

    public void updateOrderStatus(String orderId, String orderStatus) {
        String sql = "UPDATE dbo.订单表 SET 订单状态 = ? WHERE 订单编号 = ?";
        jdbcTemplate.update(sql, orderStatus, orderId);
    }

    public void deleteOrder(String orderId) {
        String sql = "DELETE FROM dbo.订单表 WHERE 订单编号 = ?";
        jdbcTemplate.update(sql, orderId);
    }
}