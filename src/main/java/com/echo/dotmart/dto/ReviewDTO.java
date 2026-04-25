
package com.echo.dotmart.dto;

import com.echo.dotmart.entity.Review;
import com.echo.dotmart.entity.ReviewImage;
import lombok.Data;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品评价响应对象 (Response DTO)
 * 用于向前端展示评论详情，包含用户信息、评分、图片列表以及当前用户的投票状态。
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
@Data
public class ReviewDTO {
    private Long reviewId;
    private Long productId;
    private String userName;
    private int rating;
    private String title;
    private String content;
    private boolean isVerifiedPurchase;
    private boolean isRecommend;
    private int helpfulCount;
    private int notHelpfulCount;
    private String createdAt;
    private List<String> images;
    private String userVote; // 当前用户的投票状态: 'helpful', 'not_helpful', null

    // 我的评论列表用
    private String productTitle;
    private String productImage;

    public static ReviewDTO fromEntity(Review r, String currentUserVote) {
        ReviewDTO dto = new ReviewDTO();
        dto.setReviewId(r.getReviewId());
        dto.setProductId(r.getProduct().getProductId());
        dto.setUserName(r.getUser().getFullName());
        dto.setRating(r.getRating());
        dto.setTitle(r.getTitle());
        dto.setContent(r.getContent());
        dto.setVerifiedPurchase(r.getIsVerifiedPurchase());
        dto.setRecommend(r.getIsRecommend());
        dto.setHelpfulCount(r.getHelpfulCount());
        dto.setNotHelpfulCount(r.getNotHelpfulCount());
        dto.setCreatedAt(r.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        dto.setImages(r.getImages().stream().map(ReviewImage::getImageUrl).collect(Collectors.toList()));
        dto.setUserVote(currentUserVote);

        if (r.getProduct() != null) {
            dto.setProductTitle(r.getProduct().getTitle());
            dto.setProductImage(r.getProduct().getMainImageUrl());
        }
        return dto;
    }
}