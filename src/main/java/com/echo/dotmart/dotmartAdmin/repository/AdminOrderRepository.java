package com.echo.dotmart.dotmartAdmin.repository;

import com.echo.dotmart.dotmartAdmin.entity.AdminUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

public interface AdminOrderRepository extends JpaRepository<AdminUserEntity, Integer> {

    // 获取所有订单（支持状态过滤）
    @Query(value = "SELECT o.order_number as orderNumber, " +
            "o.total_amount as amount, " +            // 对齐前端的 order.amount
            "o.status as status, " +
            "o.created_at as time, " +                // 对齐前端的 order.time
            "u.full_name as customer, " +             // 对齐前端的 order.customer
            "u.phone as phone, " +
            "u.email as email " +
            "FROM orders o JOIN users u ON o.user_id = u.user_id " +
            "WHERE (:status = 'all' OR o.status = :status) " +
            "ORDER BY FIELD(o.status, 'pending_payment', 'paid', 'shipping') DESC, o.created_at DESC", nativeQuery = true)
    List<Map<String, Object>> getOrders(@Param("status") String status);

    // 订单发货
    @Modifying
    @Transactional
    @Query(value = "UPDATE orders SET status = 'shipping' WHERE order_number = :orderNumber AND status = 'paid'", nativeQuery = true)
    int shipOrder(@Param("orderNumber") String orderNumber);

    // 获取订单详细基础信息
    @Query(value = "SELECT o.order_number as id, COALESCE(u.full_name, u.email) as user, u.phone as phone, " +
            "o.total_amount as amount, o.status as status, o.created_at as time, " +
            "o.shipping_address_json as address, o.order_id as internalOrderId " + // 【这里修改了字段名】
            "FROM orders o JOIN users u ON o.user_id = u.user_id " +
            "WHERE o.order_number = :orderNumber", nativeQuery = true)
    Map<String, Object> getOrderBasicDetail(@Param("orderNumber") String orderNumber);

    // 获取订单的商品清单
    // 使用 CONCAT 直接把名字和数量拼成 "商品名 x数量" 的格式
    @Query(value = "SELECT CONCAT(product_title_snapshot, ' x', quantity) " +
            "FROM order_items WHERE order_id = :orderId", nativeQuery = true)
    List<String> getOrderItemsList(@Param("orderId") Long orderId);
}