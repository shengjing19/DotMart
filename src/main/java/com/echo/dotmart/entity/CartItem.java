package com.echo.dotmart.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

/**
 * 购物车实体类 (Entity)
 * 映射数据库的 `cart_items` 表。
 * 记录哪个用户 (User) 把哪个商品 (Product) 加入了购物车，以及加购的数量。
 * 包含与 User 和 Product 的多对一关联，方便直接读取商品最新信息。
 * by shengjing19(Hisx12123)
 * 2026/2/19
 */
@Data
@Entity
@Table(name = "cart_items")
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cart_id")
    private Long cartId;

    // 关联用户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 关联商品 (查购物车时可以直接 getProduct().getPrice() 获取最新价格)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity = 1;

    // 每次更新数量时自动刷新该时间
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}