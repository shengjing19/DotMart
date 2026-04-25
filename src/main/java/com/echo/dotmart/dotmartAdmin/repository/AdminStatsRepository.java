package com.echo.dotmart.dotmartAdmin.repository;

import com.echo.dotmart.dotmartAdmin.entity.AdminUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

public interface AdminStatsRepository extends JpaRepository<AdminUserEntity, Integer> {

    @Query(value = "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status IN ('paid', 'shipping', 'completed') AND DATE(created_at) = CURDATE()", nativeQuery = true)
    java.math.BigDecimal getTodaySales();

    @Query(value = "SELECT COUNT(*) FROM orders WHERE status = 'paid'", nativeQuery = true)
    int getPendingOrderCount();

    @Query(value = "SELECT COUNT(*) FROM products", nativeQuery = true)
    int getProductCount();

    @Query(value = "SELECT COUNT(*) FROM users", nativeQuery = true)
    int getUserCount();

    @Query(value = "SELECT p.product_id as id, p.title as name, p.price as price, p.main_image_url as img, SUM(oi.quantity) as sales " +
            "FROM order_items oi JOIN orders o ON oi.order_id = o.order_id " +
            "JOIN products p ON oi.product_id = p.product_id " +
            "WHERE o.status IN ('paid', 'shipping', 'completed') " +
            "GROUP BY p.product_id ORDER BY sales DESC LIMIT :limit", nativeQuery = true)
    List<Map<String, Object>> getTopSellingProducts(@Param("limit") int limit);
}