package com.echo.dotmart.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.entity.ReturnRequest;
import com.echo.dotmart.service.AfterSalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 售后退货接口控制器 (Return Controller)
 * 处理订单售后及退货全生命周期的 HTTP 请求：
 * - 发起与取消申请 (Request)：接收前端退货诉求，处理售后申请的创建与主动撤销。
 * - 查询售后进度 (Status)：为前端提供售后单的详细快照、当前所处状态及关联订单号。
 * - 提交退货物流 (Tracking)：接收并保存用户发回退货商品时的快递公司与物流单号。
 * - 售后流转闭环 (Complete)：处理商家端的确认收货动作，标记售后流程最终完成。
 * * by shengjing19(Hisx12123)
 * 2026/2/21
 */
@RestController
@RequestMapping("/api/return")
@CrossOrigin(origins = "*")
public class ReturnController {

    @Autowired
    private AfterSalesService afterSalesService;

    // ==========================================
    // 申请相关
    // ==========================================
    @PostMapping("/request")
    public ApiResponse<Boolean> handleRequest(@RequestBody Map<String, Object> req) {
        String action = (String) req.get("action");
        String email = (String) req.get("userEmail");
        Long orderId = Long.valueOf(req.get("orderId").toString());

        try {
            if ("create".equals(action)) {
                afterSalesService.createRequest(req, email);
                return ApiResponse.success("申请提交成功", true);

            } else if ("cancel".equals(action)) {
                boolean success = afterSalesService.cancelRequest(orderId, email);
                if (success) {
                    return ApiResponse.success("取消成功", true);
                } else {
                    return ApiResponse.error("取消失败：申请已被处理或不存在");
                }
            }
            return ApiResponse.error("未知操作");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // ==========================================
    // 状态与物流相关
    // ==========================================
    @GetMapping("/status")
    public ApiResponse<ReturnRequest> getStatus(@RequestParam Long orderId) {
        ReturnRequest rr = afterSalesService.getStatus(orderId);
        if (rr != null) {
            return ApiResponse.success("获取成功", rr);
        } else {
            return ApiResponse.error("未找到相关售后记录");
        }
    }

    @PostMapping("/status")
    public ApiResponse<Boolean> updateStatus(@RequestBody Map<String, Object> req) {
        String action = (String) req.get("action");
        Long orderId = Long.valueOf(req.get("orderId").toString());

        if ("submit_tracking".equals(action)) {
            String courier = (String) req.get("courier");
            String number = (String) req.get("number");
            boolean success = afterSalesService.submitTracking(orderId, courier, number);

            if (success) {
                return ApiResponse.success("物流提交成功", true);
            } else {
                return ApiResponse.error("提交失败：申请尚未获得批准或已处理");
            }

        } else if ("complete".equals(action)) {
            boolean success = afterSalesService.completeReturn(orderId);
            return ApiResponse.success("退货已完成", success);
        }

        return ApiResponse.error("未知操作");
    }
}