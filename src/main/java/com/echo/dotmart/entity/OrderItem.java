package com.echo.dotmart.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;

/**
 * 订单商品明细实体 (Entity)
 * 映射 `order_items` 表。
 * 这里必须保存下单时的 `price` (价格快照)，以防止未来商品改价影响历史订单。
 * by shengjing19(Hisx12123)
 * 2026/2/21
 */
@Data
@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "item_id")
    private Long itemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    @JsonIgnore
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    private Integer quantity;

    // 下单时的价格快照
    @Column(name = "price_at_purchase")
    private BigDecimal price;

    // 下单时的商品名称快照
    @Column(name = "product_title_snapshot")
    private String productTitleSnapshot;
}