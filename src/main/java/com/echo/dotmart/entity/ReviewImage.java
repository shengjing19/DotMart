package com.echo.dotmart.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 评论图片实体
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
@Data
@Entity
@Table(name = "review_images")
public class ReviewImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "img_id")
    private Long imgId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id")
    private Review review;

    @Column(name = "image_url")
    private String imageUrl;
}