package com.echo.dotmart.repository;

import com.echo.dotmart.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 商品回答数据仓库 (Repository)
 * 负责 `answers` 表的数据库操作。
 * 保存用户或专家的回答数据。
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
public interface AnswerRepository extends JpaRepository<Answer, Long> {
    // 默认继承了 save, findById, delete 等方法
}