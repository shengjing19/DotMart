package com.echo.dotmart.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 优惠券实体类
 * by shengjing19(Hisx12123)
 * 2026/2/22
 */
@Data
@Entity
@Table(name = "coupons")
public class Coupon {
    @Id
    @Column(name = "coupon_id", length = 50)
    private String id; // 例如: NEWYEAR2026

    private String name;
    private String type; // fixed or percent
    private BigDecimal value;

    @Column(name = "total_quantity")
    private Integer total;

    @Column(name = "used_quantity")
    private Integer used;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    private String status;
}