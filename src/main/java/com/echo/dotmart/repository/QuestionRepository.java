package com.echo.dotmart.repository;

import com.echo.dotmart.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * 商品提问数据仓库 (Repository)
 * 负责 `questions` 表的数据库操作
 * 针对特定商品的问题列表查询逻辑。
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
public interface QuestionRepository extends JpaRepository<Question, Long> {
    /**
     * 查询某商品下的所有问题 (按提问时间倒序)
     * 对应 SQL: SELECT * FROM questions
     *          WHERE product_id = ? ORDER BY created_at DESC
     */
    List<Question> findByProductIdOrderByCreatedAtDesc(Long productId);
}