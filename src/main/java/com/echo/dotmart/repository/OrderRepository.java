package com.echo.dotmart.repository;

import com.echo.dotmart.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * 订单数据仓库 (Repository)
 * 提供按用户查询历史订单的能力，结果按创建时间倒序排列。
 * by shengjing19(Hisx12123)
 * 2026/2/21
 */
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserUserIdOrderByCreatedAtDesc(Long userId);

    // 查询所有状态为 status 且过期时间早于 time 的订单
    List<Order> findByStatusAndExpiresAtBefore(String status, java.time.LocalDateTime time);
}