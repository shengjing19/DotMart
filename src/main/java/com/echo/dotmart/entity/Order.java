package com.echo.dotmart.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单主表实体 (Entity)
 * 映射 `orders` 表。记录订单的总览信息，包括单号、金额、状态及过期时间。
 * 采用一对多关联管理具体的订单商品明细 (OrderItem)。
 * by shengjing19(Hisx12123)
 * 2026/2/21
 */
@Data
@Entity
@Table(name = "orders")
public class Order {
    // 订单ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long orderId;

    // 订单号
    @Column(name = "order_number", unique = true, nullable = false)
    private String orderNumber;

    // 下单用户ID
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 订单总金额
    @Column(name = "total_amount")
    private BigDecimal totalAmount = BigDecimal.ZERO;

    // 订单状态
    private String status = "pending_payment"; // 默认待付款

    // 订单收货地址快照
    @Column(name = "shipping_address_json", columnDefinition = "TEXT")
    private String shippingAddressJson;

    // 订单创建时间
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // 支付完成时间
    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    // 记录该订单使用的优惠券及折扣金额
    @Column(name = "coupon_id")
    private String couponId;
    @Column(name = "discount_amount")
    private BigDecimal discountAmount = BigDecimal.ZERO;

    // 支付倒计时过期时间
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    // 订单项，级联保存
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();
}