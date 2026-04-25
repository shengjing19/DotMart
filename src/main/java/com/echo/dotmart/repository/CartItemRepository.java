package com.echo.dotmart.repository;

import com.echo.dotmart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * 购物车数据仓库 (Repository)
 * 负责 `cart_items` 表的操作。
 * 包含按用户查询购物车、按用户和商品联合查询(用于判断是否已加购)、以及清空购物车等自定义方法。
 * by shengjing19(Hisx12123)
 * 2026/2/19
 */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    /**
     * 获取指定用户的购物车列表
     */
    List<CartItem> findByUserUserId(Long userId);

    /**
     * 查询某用户购物车中是否已经存在某商品 (用于累加数量逻辑)
     */
    Optional<CartItem> findByUserUserIdAndProductProductId(Long userId, Long productId);

    /**
     * 删除购物车中的指定商品
     */
    void deleteByUserUserIdAndProductProductId(Long userId, Long productId);

    /**
     * 清空某用户的所有购物车记录 (用于下单完成后)
     */
    void deleteAllByUserUserId(Long userId);
}