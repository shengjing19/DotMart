package com.echo.dotmart.repository;

import com.echo.dotmart.entity.ReviewVote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * 评价投票数据仓库 (Repository)
 * 负责 `review_votes` 表的操作，用于追踪用户对评论的点赞/踩记录。
 * 防止用户重复投票，以及判断用户当前的点赞状态。
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
public interface ReviewVoteRepository extends JpaRepository<ReviewVote, Long> {
    /**
     * 查询某用户对某条评论的投票记录
     * 用于判断用户是否已经点赞过 ('helpful' 或 'not_helpful')
     */
    Optional<ReviewVote> findByReviewReviewIdAndUserId(Long reviewId, Long userId);
}