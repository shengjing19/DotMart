package com.echo.dotmart.dto;

import lombok.Data;
import java.util.List;

/**
 * 发布评价请求对象 (Request DTO)
 * 封装前端提交的新评论数据，包含评分、文本内容及 Base64 格式的图片数组。
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
@Data
public class ReviewRequest {
    private Long productId;
    private String userEmail;
    private String title;
    private String content;
    private Integer rating;
    private List<String> images; // Base64 数组
}