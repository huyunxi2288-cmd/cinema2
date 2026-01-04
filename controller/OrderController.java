package com.cinema.controller;

import com.cinema.dto.Order;
import com.cinema.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 获取指定会员的所有订单（分页）
    @GetMapping("/member/{audienceId}")
    public List<Order> getOrdersByMemberId(@PathVariable String audienceId,
                                           @RequestParam int pageNum,
                                           @RequestParam int pageSize) {
        // 使用传递的 audienceId 查询该会员的订单
        return orderService.getOrdersByMemberId(audienceId, pageNum, pageSize);
    }

    // 获取所有订单（分页）
    @GetMapping("/list")
    public List<Order> getOrders(@RequestParam int pageNum, @RequestParam int pageSize) {
        return orderService.getOrders(pageNum, pageSize);
    }

    // 获取单个订单
    @GetMapping("/{orderId}")
    public Order getOrder(@PathVariable String orderId) {
        return orderService.getOrderById(orderId);
    }

    // 创建订单
    // 替换掉你原本的 addOrder 方法
    @PostMapping("/add")
    public String addOrder(@RequestBody java.util.Map<String, Object> payload) {
        String sessionId = (String) payload.get("sessionId");
        String seatNumbers = (String) payload.get("seatNumbers");
        Double totalPrice = Double.valueOf(payload.get("totalPrice").toString());

        // 【关键修改】从前端 payload 中获取 memberId，而不是写死
        String memberId = (String) payload.get("memberId");
        if (memberId == null) memberId = "M251201"; // 兜底方案

        String orderId = "ORD" + System.currentTimeMillis();
        String[] seats = seatNumbers.split(",");

        orderService.createFullOrder(orderId, memberId, sessionId, seats, totalPrice);

        return orderId;
    }

    // 更新订单状态
    @PutMapping("/update/{orderId}")
    public String updateOrderStatus(@PathVariable String orderId, @RequestBody Order order) {
        orderService.updateOrderStatus(orderId, order.getOrderStatus());
        return "Order status updated successfully";
    }

    // 删除订单
    @DeleteMapping("/delete/{orderId}")
    public String deleteOrder(@PathVariable String orderId) {
        orderService.deleteOrder(orderId);
        return "Order deleted successfully";
    }
}

