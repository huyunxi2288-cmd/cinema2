package com.cinema.dao;
import java.util.Map;
import com.cinema.dto.OrderDetail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderDetailDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 根据订单编号查询明细
    public List<OrderDetail> findByOrderId(String orderId) {
        String sql = "SELECT * FROM 订单明细表 WHERE 订单编号 = ?";

        return jdbcTemplate.query(
                sql,
                new Object[]{orderId},
                (rs, rowNum) ->
                        new OrderDetail(
                                rs.getString("明细编号"),
                                rs.getString("订单编号"),
                                rs.getString("商品类型"),
                                rs.getString("商品编号"),
                                rs.getInt("数量"),
                                rs.getDouble("单价"),
                                rs.getDouble("小计金额")
                        )
        );
    }
    public List<Map<String, Object>> getOrderDetailExtended(String orderId) {
        // 💡 必须用 LIKE 关联，因为 d.商品编号 是 "S409642_1排1座"，而 s.场次编号 是 "S409642"
        String sql = "SELECT d.订单编号, m.电影名称, h.影厅名称, s.放映时间, d.单价, d.商品编号 " +
                "FROM dbo.订单明细表 d " +
                "LEFT JOIN dbo.场次表 s ON d.商品编号 LIKE s.场次编号 + '%' " +
                "LEFT JOIN dbo.电影表 m ON s.电影编号 = m.电影编号 " +
                "LEFT JOIN dbo.影厅表 h ON s.影厅编号 = h.影厅编号 " +
                "WHERE d.订单编号 = ?";

        return jdbcTemplate.queryForList(sql, orderId);
    }
    // 添加订单明细
    public void addOrderDetail(OrderDetail detail) {
        String sql = "INSERT INTO 订单明细表 " +
                "(明细编号, 订单编号, 商品类型, 商品编号, 数量, 单价, 小计金额) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        jdbcTemplate.update(
                sql,
                detail.getDetailId(),
                detail.getOrderId(),
                detail.getProductType(),
                detail.getProductId(),
                detail.getQuantity(),
                detail.getUnitPrice(),
                detail.getSubtotal()
        );
    }

    // 根据明细编号删除
    public void deleteByDetailId(String detailId) {
        String sql = "DELETE FROM 订单明细表 WHERE 明细编号 = ?";
        jdbcTemplate.update(sql, detailId);
    }
}
