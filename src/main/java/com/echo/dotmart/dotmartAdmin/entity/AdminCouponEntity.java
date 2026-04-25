package com.echo.dotmart.dotmartAdmin.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "coupons")
public class AdminCouponEntity {
    @Id
    @Column(name = "coupon_id",length = 50)
    @JsonProperty("id")
    private String couponId;

    private String name;
    private String type;
    private BigDecimal value;

    @Column(name = "total_quantity")
    @JsonProperty("total")
    private Integer totalQuantity;

    @Column(name = "used_quantity")
    @JsonProperty("used")
    private Integer usedQuantity = 0;

    @Column(name = "expiry_date")
    @JsonProperty("expiry")
    @JsonFormat(pattern = "yyyy-MM-dd") // 严格按照 YYYY-MM-DD 格式化返回给前端
    private LocalDate expiryDate;

    private String status = "active"; // active 或 disabled

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}