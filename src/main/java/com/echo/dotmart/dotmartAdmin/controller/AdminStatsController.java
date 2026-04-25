package com.echo.dotmart.dotmartAdmin.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.dotmartAdmin.repository.AdminStatsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/dotmartAdmin/api/admin/stats")
@CrossOrigin(origins = "*")
public class AdminStatsController {

    @Autowired
    private AdminStatsRepository statsRepository;

    @GetMapping
    public ApiResponse<Map<String, Object>> getStats() {
        Map<String, Object> data = new HashMap<>();
        data.put("sales", statsRepository.getTodaySales());
        data.put("pending", statsRepository.getPendingOrderCount());
        data.put("products", statsRepository.getProductCount());
        data.put("users", statsRepository.getUserCount());
        data.put("topProducts", statsRepository.getTopSellingProducts(5));

        return ApiResponse.success("获取成功", data);
    }
}