package com.echo.dotmart.repository;

import com.echo.dotmart.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * 商品评价数据仓库 (Repository)
 * 负责 `reviews` 表的数据库操作
 * 支持按商品或用户维度查询评论。
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
public interface ReviewRepository extends JpaRepository<Review, Long> {
    /**
     * 获取指定商品的评论列表 (按时间倒序)
     */
    List<Review> findByProductProductIdOrderByCreatedAtDesc(Long productId);
    /**
     * 获取指定用户的评论列表 (用于"我的评价"页面)
     */
    List<Review> findByUserUserIdOrderByCreatedAtDesc(Long userId);
}