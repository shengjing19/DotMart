package com.echo.dotmart.dto;

import lombok.Data;

/**
 * 用户个人评价传输对象
 */
@Data
public class MyReviewDTO {
    private Long reviewId;
    private Long productId;
    private Integer rating;
    private String title;
    private String content;
    private String createdAt;

    // 关联的商品信息
    private String productTitle;
    private String productImage;
}