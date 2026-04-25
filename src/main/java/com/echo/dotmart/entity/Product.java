package com.echo.dotmart.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "category_id")
    private Integer categoryId;

    @Column(nullable = false)
    private String title;

    @Column(name = "sub_title")
    private String subTitle;

    @Column(name = "main_image_url")
    private String mainImageUrl;

    private BigDecimal price;

    @Column(name = "original_price")
    private BigDecimal originalPrice;

    @Column(name = "stock_quantity")
    private Integer stockQuantity;

    @Column(name = "max_purchase_quantity")
    private Integer maxPurchaseQuantity;

    private String status = "active";

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "shipping_info", columnDefinition = "TEXT")
    private String shippingInfo;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;


    // 商品图片
    // cascade = CascadeType.ALL 表示删商品时自动删图片
    // orphanRemoval = true 表示从列表中移除图片时数据库也删掉
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC") // 自动按顺序取
    private List<ProductImage> images = new ArrayList<>();

    // 商品规格
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductSpec> specs = new ArrayList<>();
}