package com.echo.dotmart.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 售后退货单实体 (Return Request)
 */
@Data
@Entity
@Table(name = "return_requests")
public class ReturnRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Long requestId;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "items_json", columnDefinition = "TEXT")
    private String itemsJson;

    private String reason;
    private String comment;

    @Column(name = "refund_method")
    private String refundMethod;

    @Column(name = "refund_amount")
    private BigDecimal refundAmount;

    private String status; // requested, approved, rejected, returning, completed, cancelled

    @Column(name = "courier_name")
    private String courierName;

    @Column(name = "tracking_number")
    private String trackingNumber;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // --- 供前端展示的非数据库字段 ---
    @Transient
    private String orderNumber;
}