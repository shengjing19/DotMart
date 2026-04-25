package com.echo.dotmart.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 评论投票实体
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
@Data
@Entity
@Table(name = "review_votes")
public class ReviewVote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id")
    private Review review;

    @Column(name = "user_id")
    private Long userId; // 这里可以直接存ID简化查询，也可以关联User对象

    @Column(name = "vote_type")
    private String voteType; // 'helpful' or 'not_helpful'
}