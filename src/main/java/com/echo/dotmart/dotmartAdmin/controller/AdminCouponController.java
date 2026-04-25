package com.echo.dotmart.dotmartAdmin.controller;

import com.echo.dotmart.dotmartAdmin.entity.AdminCouponEntity;
import com.echo.dotmart.dotmartAdmin.repository.AdminCouponRepository;
import com.echo.dotmart.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dotmartAdmin/api/admin/coupons")
@CrossOrigin(origins = "*")
public class AdminCouponController {

    @Autowired
    private AdminCouponRepository couponRepository;

    @GetMapping
    public ApiResponse<List<AdminCouponEntity>> getAll() {
        return ApiResponse.successList(couponRepository.findAllByOrderByCreatedAtDesc());
    }

    // 只使用一个 @RequestBody Map 接收所有请求，避免 Stream 重复读取报错
    @PostMapping
    public ApiResponse<Boolean> handleAction(@RequestBody Map<String, Object> req) {
        String action = (String) req.get("action");

        try {
            if ("add".equals(action)) {
                String id = (String) req.get("id");
                if (couponRepository.existsById(id)) {
                    return ApiResponse.error("创建失败：优惠券代码已存在");
                }

                // 手动从 Map 中组装实体类
                AdminCouponEntity coupon = new AdminCouponEntity();
                coupon.setCouponId(id);
                coupon.setName((String) req.get("name"));
                coupon.setType((String) req.get("type"));
                coupon.setValue(new BigDecimal(req.get("value").toString()));
                coupon.setTotalQuantity(Integer.valueOf(req.get("total").toString()));
                coupon.setExpiryDate(LocalDate.parse((String) req.get("expiry")));

                couponRepository.save(coupon);
                return ApiResponse.success("创建成功", true);

            } else if ("toggle".equals(action)) {
                String id = (String) req.get("id");
                String currentStatus = (String) req.get("currentStatus");
                String newStatus = "active".equals(currentStatus) ? "disabled" : "active";
                couponRepository.updateStatus(id, newStatus);
                return ApiResponse.success("状态更新成功", true);

            } else if ("delete".equals(action)) {
                couponRepository.deleteById((String) req.get("id"));
                return ApiResponse.success("删除成功", true);
            }
            return ApiResponse.error("未知操作");
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("系统错误: " + e.getMessage());
        }
    }
}