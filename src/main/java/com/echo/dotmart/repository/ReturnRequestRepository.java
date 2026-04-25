package com.echo.dotmart.repository;

import com.echo.dotmart.entity.ReturnRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 售后退货数据仓库 (Return Request Repository)
 * 处理退货申请底层数据库交互的核心接口：
 * - 负责 `return_requests` 表的持久化与原生查询。
 * - 统计并拦截同一订单的重复售后请求。
 * - 查询订单最新的一条退货流转记录。
 * - 提供安全的原子化状态更新（取消、提交物流、完成退货）。
 * by shengjing19(Hisx12123)
 * 2026/2/24
 */
public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {

    // 检查订单是否已有活跃的售后申请 (排除已拒绝和已取消的)
    @Query("SELECT COUNT(r) FROM ReturnRequest r WHERE r.orderId = :orderId AND r.status NOT IN ('rejected', 'cancelled')")
    int countActiveRequests(@Param("orderId") Long orderId);

    // 获取订单最新的一条退货记录
    ReturnRequest findTopByOrderIdOrderByCreatedAtDesc(Long orderId);

    // 取消申请 (仅限 requested 状态)
    @Modifying
    @Query("UPDATE ReturnRequest r SET r.status = 'cancelled' WHERE r.orderId = :orderId AND r.userId = :userId AND r.status = 'requested'")
    int cancelRequest(@Param("orderId") Long orderId, @Param("userId") Long userId);

    // 用户提交物流信息 (仅限 approved 状态)
    @Modifying
    @Query("UPDATE ReturnRequest r SET r.courierName = :courier, r.trackingNumber = :number, r.status = 'returning' WHERE r.orderId = :orderId AND r.status = 'approved'")
    int updateTrackingInfo(@Param("orderId") Long orderId, @Param("courier") String courier, @Param("number") String number);

    // 商家确认收货/退款完成 (测试模拟用)
    @Modifying
    @Query("UPDATE ReturnRequest r SET r.status = 'completed' WHERE r.orderId = :orderId")
    int completeReturn(@Param("orderId") Long orderId);
}