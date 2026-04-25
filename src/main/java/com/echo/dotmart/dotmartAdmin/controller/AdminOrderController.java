package com.echo.dotmart.dotmartAdmin.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.dotmartAdmin.repository.AdminOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dotmartAdmin/api/admin/orders")
@CrossOrigin(origins = "*")
public class AdminOrderController {

    @Autowired
    private AdminOrderRepository orderRepository;

    @GetMapping
    public ApiResponse<Object> getOrders(
            @RequestParam(defaultValue = "all") String status,
            @RequestParam(required = false) String id) {

        // 订单详情查询分支
        if (id != null && !id.isEmpty()) {
            // 获取包含地址的基础信息
            Map<String, Object> basicDetail = orderRepository.getOrderBasicDetail(id);

            if (basicDetail != null && !basicDetail.isEmpty()) {
                // JPA 返回的 Map 通常是不可变的，所以我们 new 一个 HashMap 来追加数据
                Map<String, Object> fullDetail = new HashMap<>(basicDetail);

                // 拿到真实的自增主键，去查询商品清单
                Long internalOrderId = Long.valueOf(fullDetail.get("internalOrderId").toString());
                List<String> items = orderRepository.getOrderItemsList(internalOrderId);

                // 把商品清单塞进返回体
                fullDetail.put("items", items);
                // 把内部不需要展示的 ID 移除，保持数据干净
                fullDetail.remove("internalOrderId");

                return ApiResponse.success("获取成功", fullDetail);
            }
            return ApiResponse.error("订单不存在");
        }

        // 原本的列表查询分支保持不变
        String dbStatus = status.equals("pending") ? "paid" : status;
        return ApiResponse.success("获取成功", orderRepository.getOrders(dbStatus));
    }

    @PostMapping
    public ApiResponse<Boolean> handleAction(@RequestBody Map<String, Object> req) {
        String action = (String) req.get("action");
        String orderId = (String) req.get("id"); // 对应 orderNumber

        if ("ship".equals(action)) {
            boolean success = orderRepository.shipOrder(orderId) > 0;
            return success ? ApiResponse.success("发货成功", true) : ApiResponse.error("发货失败，订单可能未支付或已发货");
        }
        return ApiResponse.error("未知操作");
    }
}