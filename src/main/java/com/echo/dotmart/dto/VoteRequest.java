package com.echo.dotmart.dto;

import lombok.Data;

/**
 * 评价投票请求对象 (Request DTO)
 * 用于处理用户对评论的 "有用/无用" 投票操作。
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
@Data
public class VoteRequest {
    private Long reviewId;
    private String userEmail;
    private String type; // helpful / not_helpful
}