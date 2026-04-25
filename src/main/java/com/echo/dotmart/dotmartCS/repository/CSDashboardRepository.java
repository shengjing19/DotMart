package com.echo.dotmart.dotmartCS.repository;

import com.echo.dotmart.dotmartCS.entity.CustomerServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

public interface CSDashboardRepository extends JpaRepository<CustomerServiceEntity, Long> {

    // 搜索订单 (合并老代码的 exact 和 email 模糊查询)
    @Query(value = "SELECT o.order_id as id, o.order_number as orderNumber, u.full_name as customer, u.email as email, " +
            "o.total_amount as amount, o.status as rawStatus, o.created_at as date, " +
            "(SELECT product_title_snapshot FROM order_items WHERE order_id = o.order_id LIMIT 1) as title " +
            "FROM orders o JOIN users u ON o.user_id = u.user_id " +
            "WHERE o.order_number = :query OR u.email = :query " +
            "ORDER BY o.created_at DESC", nativeQuery = true)
    List<Map<String, Object>> searchOrders(@Param("query") String query);

    // 获取待审核售后记录
    @Query(value = "SELECT r.request_id as requestId, r.order_id as orderId, o.order_number as orderNumber, " +
            "u.email as email, u.full_name as customer, r.reason as reason, r.comment as comment, " +
            "r.refund_amount as amount, r.items_json as itemsJson, r.created_at as date " +
            "FROM return_requests r " +
            "JOIN orders o ON r.order_id = o.order_id " +
            "JOIN users u ON r.user_id = u.user_id " +
            "WHERE r.status = 'requested' ORDER BY r.created_at ASC", nativeQuery = true)
    List<Map<String, Object>> getPendingReturnRequests();

    // 更新售后状态
    @Modifying
    @Transactional
    @Query(value = "UPDATE return_requests SET status = :status WHERE order_id = :orderId AND status = 'requested'", nativeQuery = true)
    int updateReturnStatus(@Param("orderId") Long orderId, @Param("status") String status);
}