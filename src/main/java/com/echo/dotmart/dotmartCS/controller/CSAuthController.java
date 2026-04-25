package com.echo.dotmart.dotmartCS.controller;

import com.echo.dotmart.common.ApiResponse; // 跨包调用主程序的通用返回类
import com.echo.dotmart.dotmartCS.service.CSAuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 客服登录/登出控制器
 */
@RestController
@RequestMapping("/dotmartCS/api/cs")
@CrossOrigin(origins = "*")
public class CSAuthController {

    @Autowired
    private CSAuthService csAuthService;

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, String> req) {
        String workId = req.getOrDefault("workId", "");
        String password = req.getOrDefault("password", "");

        Map<String, Object> agentData = csAuthService.login(workId, password);

        if (agentData != null) {
            // 将 agentData 包装在 key 为 "agent" 的 map 中返回，以适配前端
            return ApiResponse.success("登录成功", Map.of("agent", agentData));
        } else {
            return ApiResponse.error("工号或密码错误");
        }
    }

    @PostMapping("/logout")
    public ApiResponse<Boolean> logout(@RequestBody Map<String, Long> req, HttpServletRequest request) {
        Long csId = req.get("csId");
        boolean success = csAuthService.logout(csId);

        // 销毁 Session
        if (request.getSession(false) != null) {
            request.getSession().invalidate();
        }

        return ApiResponse.success("登出成功", success);
    }
}