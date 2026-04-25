package com.echo.dotmart.dto;

import com.echo.dotmart.entity.Order;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单展示对象 (Response DTO)
 * 封装订单详情及状态，包含：
 * 剩余支付秒数计算 (remainingSeconds)
 * 模拟的物流追踪日志 (trackingLogs)
 * by shengjing19(Hisx12123)
 * 2026/2/21
 */
@Data
public class OrderDTO {
    private Long orderId;
    private String orderNumber;
    private BigDecimal totalAmount;
    private String status;
    private String createdAt;
    private long remainingSeconds; // 剩余支付时间
    //用于前端判断按钮显示逻辑的售后状态
    private String returnStatus;

    private List<Map<String, Object>> items = new ArrayList<>();
    private List<Map<String, String>> trackingLogs = new ArrayList<>(); // 物流日志

    public static OrderDTO fromEntity(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setOrderId(order.getOrderId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        if (order.getCreatedAt() != null) {
            dto.setCreatedAt(order.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }

        // 计算支付倒计时
        if (order.getExpiresAt() != null && "pending_payment".equals(order.getStatus())) {
            long seconds = Duration.between(LocalDateTime.now(), order.getExpiresAt()).getSeconds();
            dto.setRemainingSeconds(Math.max(seconds, 0));
        } else {
            dto.setRemainingSeconds(0);
        }

        // 映射商品详情
        dto.setItems(order.getItems().stream().map(item -> {
            Map<String, Object> map = new HashMap<>();
            map.put("productId", item.getProduct().getProductId());
            map.put("title", item.getProduct().getTitle());
            map.put("mainImageUrl", item.getProduct().getMainImageUrl());
            map.put("price", item.getPrice());
            map.put("quantity", item.getQuantity());
            return map;
        }).collect(Collectors.toList()));

        return dto;
    }
}