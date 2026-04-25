package com.echo.dotmart.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.dto.OrderDTO;
import com.echo.dotmart.entity.Order;
import com.echo.dotmart.exception.OutOfStockException;
import com.echo.dotmart.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单接口控制器 (Order Controller)
 * 处理订单全生命周期的 HTTP 请求：
 * - 结算购物车 (Checkout)
 * - 查询订单列表 (History)
 * - 查询订单状态详情及物流 (Status)
 * - 取消订单 (Cancel)
 * - 优惠券操作
 *  by shengjing19(Hisx12123)
 *  2026/2/21
 */
@RestController
@RequestMapping("/api/order")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 下单结算
     */
    @PostMapping("/checkout")
    public ApiResponse<Map<String, Object>> checkout(@RequestBody Map<String, String> request) {
        String userEmail = request.get("userEmail");
        Map<String, Object> result = new HashMap<>();

        try {
            Order order = orderService.checkout(userEmail);
            result.put("orderId", order.getOrderId());
            result.put("orderNumber", order.getOrderNumber());
            return ApiResponse.success("下单成功", result);

        } catch (OutOfStockException e) {
            // 精准捕获库存不足异常，向前端发送暗号
            result.put("errorType", "OUT_OF_STOCK");
            return ApiResponse.error(e.getMessage());

        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 历史订单
     */
    @GetMapping("historyOrders") // 映射为 /api/order/historyOrders
    public ApiResponse<List<OrderDTO>> getOrders(@RequestParam String userEmail) {
        return ApiResponse.successList(orderService.getUserOrders(userEmail));
    }

    /**
     * 订单状态查询
     */
    @GetMapping("/status")
    public ApiResponse<OrderDTO> getOrderStatus(@RequestParam Long orderId) {
        OrderDTO dto = orderService.getOrderStatus(orderId);
        if (dto != null) {
            return ApiResponse.success(dto);
        }
        return ApiResponse.error("Order not found");
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancel")
    public ApiResponse<Boolean> cancelOrder(@RequestBody Map<String, Long> request) {
        Long orderId = request.get("orderId");
        boolean success = orderService.cancelOrder(orderId);
        return success ? ApiResponse.success(true) : ApiResponse.error("取消失败");
    }

    /**
     * 应用或移除优惠券
     */
    @PostMapping("/applyCoupon")
    public ApiResponse<Map<String, Object>> applyCoupon(@RequestBody Map<String, String> req) {
        try {
            // 获取前端参数
            String action = req.getOrDefault("action", "apply");
            String userEmail = req.get("userEmail");
            Long orderId = Long.valueOf(req.get("orderId"));
            String couponId = req.get("couponId"); // 注意：如果是 remove，前端不会传这个字段

            // 调用业务层
            Map<String, Object> result = orderService.handleCoupon(action, userEmail, orderId, couponId);
            return ApiResponse.success("操作成功", result);

        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}