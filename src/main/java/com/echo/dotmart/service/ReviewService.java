package com.echo.dotmart.service;

import com.echo.dotmart.config.WebConfig;
import com.echo.dotmart.dto.MyReviewDTO;
import com.echo.dotmart.dto.ReviewDTO;
import com.echo.dotmart.dto.ReviewRequest;
import com.echo.dotmart.entity.*;
import com.echo.dotmart.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 评价模块业务服务 (Review Service)
 * 获取带状态的评论列表（包含当前用户是否点赞）。
 * 解析前端上传的 Base64 图片字符串，保存为本地文件。
 * 处理点赞、取消点赞、切换状态（有用/无用）的原子操作。
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
@Service
public class ReviewService {

    @Autowired private ReviewRepository reviewRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private ReviewVoteRepository voteRepository;

    // 获取评论列表 (包含当前用户的点赞状态)
    public List<ReviewDTO> getReviews(Long productId, String userEmail) {
        User currentUser = (userEmail != null) ? userRepository.findByEmail(userEmail).orElse(null) : null;
        Long currentUserId = (currentUser != null) ? currentUser.getUserId() : null;

        List<Review> reviews = reviewRepository.findByProductProductIdOrderByCreatedAtDesc(productId);

        return reviews.stream().map(r -> {
            // 查询当前用户对该评论的投票状态 ('helpful' / 'not_helpful' / null)
            String myVote = null;
            if (currentUserId != null) {
                Optional<ReviewVote> vote = voteRepository.findByReviewReviewIdAndUserId(r.getReviewId(), currentUserId);
                if (vote.isPresent()) myVote = vote.get().getVoteType();
            }
            return ReviewDTO.fromEntity(r, myVote);
        }).collect(Collectors.toList());
    }

    // 发表评论 (含图片存储逻辑)
    @Transactional
    public void addReview(ReviewRequest req) {
        User user = userRepository.findByEmail(req.getUserEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Review review = new Review();
        review.setProduct(product);
        review.setUser(user);
        review.setTitle(req.getTitle());
        review.setContent(req.getContent());
        review.setRating(req.getRating());
        review.setIsVerifiedPurchase(true); // 模拟已购买
        review.setIsRecommend(req.getRating() >= 4);

        // 处理图片
        if (req.getImages() != null && !req.getImages().isEmpty()) {
            for (String base64 : req.getImages()) {
                String imageUrl = saveBase64Image(base64);
                if (imageUrl != null) {
                    ReviewImage img = new ReviewImage();
                    img.setReview(review);
                    img.setImageUrl(imageUrl);
                    review.getImages().add(img);
                }
            }
        }
        reviewRepository.save(review);
    }

    // 投票逻辑
    @Transactional
    public int toggleVote(Long reviewId, String userEmail, String type) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not found"));
        Review review = reviewRepository.findById(reviewId).orElseThrow(() -> new RuntimeException("Review not found"));

        Optional<ReviewVote> existingVoteOpt = voteRepository.findByReviewReviewIdAndUserId(reviewId, user.getUserId());

        if (existingVoteOpt.isPresent()) {
            ReviewVote vote = existingVoteOpt.get();
            if (vote.getVoteType().equals(type)) {
                // 取消投票
                voteRepository.delete(vote);
                updateReviewCount(review, type, -1);
                return 2; // Cancelled
            } else {
                // 切换投票
                String oldType = vote.getVoteType();
                vote.setVoteType(type);
                voteRepository.save(vote);
                updateReviewCount(review, oldType, -1);
                updateReviewCount(review, type, 1);
                return 3; // Switched
            }
        } else {
            // 新增投票
            ReviewVote newVote = new ReviewVote();
            newVote.setReview(review);
            newVote.setUserId(user.getUserId());
            newVote.setVoteType(type);
            voteRepository.save(newVote);
            updateReviewCount(review, type, 1);
            return 1; // Added
        }
    }

    // 更新计数
    private void updateReviewCount(Review review, String type, int delta) {
        if ("helpful".equals(type)) {
            review.setHelpfulCount(review.getHelpfulCount() + delta);
        } else {
            review.setNotHelpfulCount(review.getNotHelpfulCount() + delta);
        }
        reviewRepository.save(review);
    }

    // 保存 Base64 到本地文件
    private String saveBase64Image(String base64Str) {
        try {
            if (base64Str.contains(",")) base64Str = base64Str.split(",")[1];
            byte[] bytes = Base64.getDecoder().decode(base64Str);

            // 确保目录存在 (截取 "file:" 后的路径)
            String uploadDir = WebConfig.UPLOAD_FOLDER.replace("file:", "");
            File dir = new File(uploadDir + "review/");
            if (!dir.exists()) dir.mkdirs();

            String fileName = UUID.randomUUID().toString() + ".jpg";
            File file = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(bytes);
            }
            // 返回访问 URL
            return "/uploads/review/" + fileName;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 获取用户的所有评价记录 (附带商品简略信息)
     */
    public List<MyReviewDTO> getUserReviews(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("用户不存在"));

        List<Review> reviews = reviewRepository.findByUserUserIdOrderByCreatedAtDesc(user.getUserId());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        return reviews.stream().map(r -> {
            MyReviewDTO dto = new MyReviewDTO();
            dto.setReviewId(r.getReviewId());
            dto.setRating(r.getRating());
            dto.setTitle(r.getTitle());
            dto.setContent(r.getContent());

            if (r.getCreatedAt() != null) {
                dto.setCreatedAt(r.getCreatedAt().format(formatter));
            }

            // 提取关联的商品信息
            if (r.getProduct() != null) {
                dto.setProductId(r.getProduct().getProductId());
                dto.setProductTitle(r.getProduct().getTitle());
                dto.setProductImage(r.getProduct().getMainImageUrl());
            }

            return dto;
        }).collect(Collectors.toList());
    }
}