package com.echo.dotmart.service;

import com.echo.dotmart.dto.CartItemDTO;
import com.echo.dotmart.dto.CartRequest;
import com.echo.dotmart.entity.CartItem;
import com.echo.dotmart.entity.Product;
import com.echo.dotmart.entity.User;
import com.echo.dotmart.repository.CartItemRepository;
import com.echo.dotmart.repository.ProductRepository;
import com.echo.dotmart.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 购物车业务服务 (Cart Service)
 * 功能：
 * 连表抓取商品最新状态。
 * 根据前端传来的 action 动作路由到具体的增删改方法。
 * 处理重复添加时的数量累加逻辑
 * by shengjing19(Hisx12123)
 * 2026/2/19
 */
@Service
public class CartService {

    @Autowired private CartItemRepository cartItemRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ProductRepository productRepository;

    /**
     * 获取用户购物车列表
     */
    public List<CartItemDTO> getCart(String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElse(null);
        if (user == null) return List.of();

        List<CartItem> cartItems = cartItemRepository.findByUserUserId(user.getUserId());
        return cartItems.stream()
                .map(CartItemDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * 统一处理购物车的写入操作 (增、删、改)
     */
    @Transactional
    public boolean handleCartAction(CartRequest req) {
        User user = userRepository.findByEmail(req.getUserEmail()).orElse(null);
        if (user == null || req.getProductId() == null) return false;

        Long userId = user.getUserId();
        Long productId = req.getProductId();

        switch (req.getAction()) {
            case "add":
                int addQty = (req.getQuantity() != null) ? req.getQuantity() : 1;
                return addToCart(user, productId, addQty);
            case "update":
                int updateQty = (req.getQuantity() != null) ? req.getQuantity() : 1;
                return updateQuantity(userId, productId, updateQty);
            case "remove":
                cartItemRepository.deleteByUserUserIdAndProductProductId(userId, productId);
                return true;
            default:
                return false;
        }
    }

    // 内部私有方法：添加商品 (存在则累加，不存在则新建)
    private boolean addToCart(User user, Long productId, int quantity) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return false;

        Optional<CartItem> existingItem = cartItemRepository.findByUserUserIdAndProductProductId(user.getUserId(), productId);

        if (existingItem.isPresent()) {
            // 已存在，数量累加
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item);
        } else {
            // 不存在，新增记录
            CartItem newItem = new CartItem();
            newItem.setUser(user);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            cartItemRepository.save(newItem);
        }
        return true;
    }

    // 内部私有方法：直接修改数量
    private boolean updateQuantity(Long userId, Long productId, int quantity) {
        Optional<CartItem> existingItem = cartItemRepository.findByUserUserIdAndProductProductId(userId, productId);
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            // 如果前端传过来的数量为0，直接当做删除处理
            if (quantity <= 0) {
                cartItemRepository.delete(item);
            } else {
                item.setQuantity(quantity);
                cartItemRepository.save(item);
            }
            return true;
        }
        return false;
    }
}