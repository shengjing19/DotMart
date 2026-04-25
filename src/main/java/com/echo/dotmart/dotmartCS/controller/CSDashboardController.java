package com.echo.dotmart.dotmartCS.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.dotmartCS.repository.CSDashboardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dotmartCS/api/cs")
@CrossOrigin(origins = "*")
public class CSDashboardController {

    @Autowired
    private CSDashboardRepository dashboardRepository;

    // 订单查询
    @GetMapping("/orders")
    public ApiResponse<List<Map<String, Object>>> searchOrders(@RequestParam("q") String query) {
        if (query == null || query.trim().isEmpty()) {
            return ApiResponse.error("查询条件不能为空");
        }
        return ApiResponse.successList(dashboardRepository.searchOrders(query.trim()));
    }

    // 售后查询
    @GetMapping("/returns")
    public ApiResponse<List<Map<String, Object>>> getPendingReturns() {
        return ApiResponse.successList(dashboardRepository.getPendingReturnRequests());
    }

    // 售后审批
    @PostMapping("/returns")
    public ApiResponse<Boolean> handleReturn(@RequestBody Map<String, Object> req) {
        String action = (String) req.get("action");
        Long orderId = Long.valueOf(req.get("orderId").toString());

        String newStatus = "approve".equals(action) ? "approved" : "rejected";
        int updated = dashboardRepository.updateReturnStatus(orderId, newStatus);

        if (updated > 0) {
            return ApiResponse.success("操作成功", true);
        } else {
            return ApiResponse.error("操作失败：申请尚未获得批准或已处理");
        }
    }
}