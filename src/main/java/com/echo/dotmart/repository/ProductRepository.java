package com.echo.dotmart.repository;

import com.echo.dotmart.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
    * 获取今日特惠 (original > price, 随机8个)
    * nativeQuery = true 表示直接写原生 SQL
    * 因为 JPQL 不支持 ORDER BY RAND()
    */
    @Query(value = "SELECT * FROM products WHERE status = 'active' " +
            "AND original_price > price ORDER BY RAND() LIMIT 8", nativeQuery = true)
    List<Product> findDeals();

    /**
    * 根据分类获取 (查本级 OR 子级)
    * 需要连表查询 categories c
    */
    @Query(value = "SELECT p.* FROM products p " +
            "LEFT JOIN categories c ON p.category_id = c.category_id " +
            "WHERE p.status = 'active' " +
            "AND (p.category_id = :catId OR c.parent_id = :catId)", nativeQuery = true)
    List<Product> findByCategory(@Param("catId") Integer categoryId);

    /**
     * 搜索 (模糊查询)
     * JPA 命名规则：Title包含 OR Description包含
     */
    List<Product> findByStatusAndTitleContainingOrDescriptionContainingOrderByCreatedAtDesc(
            String status, String titleKeyword, String descKeyword);

    /*=========2026/2/21 添加新方法============*/
    /**
     * 安全扣减库存 (乐观锁思想)
     * 返回受影响的行数，如果为0说明库存不足
     */
    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.stockQuantity = p.stockQuantity - :quantity " +
            "WHERE p.productId = :productId AND p.stockQuantity >= :quantity")
    int reduceStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    /**
     * 恢复库存 (用于取消订单)
     */
    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.stockQuantity = p.stockQuantity + :quantity " +
            "WHERE p.productId = :productId")
    void increaseStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}