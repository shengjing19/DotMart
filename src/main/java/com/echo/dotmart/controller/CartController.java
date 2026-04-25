package com.echo.dotmart.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.dto.CartItemDTO;
import com.echo.dotmart.dto.CartRequest;
import com.echo.dotmart.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 购物车控制器 (Cart Controller)
 * 处理与购物车相关的所有 HTTP 请求。
 * - GET: 用于页面初始化和刷新时拉取最新的购物车商品列表。
 * - POST: 采用 Action 路由模式，处理商品的加入、数量修改和移除操作。
 * by shengjing19(Hisx12123)
 * 2026/2/19
 */
@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * 获取用户的购物车数据
     */
    @GetMapping
    public ApiResponse<List<CartItemDTO>> getCart(@RequestParam String userEmail) {
        if (userEmail == null || userEmail.isEmpty()) {
            return ApiResponse.error("User email is required");
        }
        List<CartItemDTO> cart = cartService.getCart(userEmail);
        return ApiResponse.successList(cart);
    }

    /**
     * 统一处理购物车的写入操作 (添加、更新数量、删除)
     */
    @PostMapping
    public ApiResponse<Map<String, Boolean>> updateCart(@RequestBody CartRequest request) {
        boolean success = cartService.handleCartAction(request);
        // 为了严格匹配前端 `data.js` 中 `return json.success` 的判断，用 Map 包装返回
        if (success) {
            return ApiResponse.success(Map.of("success", true));
        } else {
            return ApiResponse.error("操作失败，请检查商品库存或用户状态");
        }
    }
}