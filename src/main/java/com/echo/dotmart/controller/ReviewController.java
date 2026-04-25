package com.echo.dotmart.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.dto.*;
import com.echo.dotmart.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 商品评论控制器
 * 处理与商品评论相关的核心业务：
 * 评论列表查询 (支持按商品ID或用户Email过滤)
 * 发布新评论 (处理文本及Base64图片上传)
 * 评论投票交互 (有用/无用点赞)
 * 我的评价
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ReviewController {

    @Autowired private ReviewService reviewService;

    // 获取评论列表
    @GetMapping("/reviews")
    public ApiResponse<List<ReviewDTO>> getReviews(
            @RequestParam Long productId,
            @RequestParam(required = false) String userEmail) {
        return ApiResponse.successList(reviewService.getReviews(productId, userEmail));
    }

    // 发表评论
    @PostMapping("/reviews")
    public ApiResponse<Boolean> addReview(@RequestBody ReviewRequest req) {
        try {
            reviewService.addReview(req);
            return ApiResponse.success("评论发布成功", true);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // 投票
    @PostMapping("/reviews/vote")
    public ApiResponse<Map<String, Object>> vote(@RequestBody VoteRequest req) {
        try {
            int status = reviewService.toggleVote(req.getReviewId(), req.getUserEmail(), req.getType());
            // 前端只关心 success: true
            return ApiResponse.success(Map.of("status", status));
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取我的评价列表
     */
    @GetMapping("/my-reviews")
    public ApiResponse<List<MyReviewDTO>> getMyReviews(@RequestParam String userEmail) {
        try {
            List<MyReviewDTO> reviews = reviewService.getUserReviews(userEmail);
            return ApiResponse.successList(reviews);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}