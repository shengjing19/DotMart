package com.echo.dotmart.dotmartAdmin.controller;

import com.echo.dotmart.dotmartAdmin.entity.AdminUserEntity;
import com.echo.dotmart.dotmartAdmin.repository.AdminUserRepository;
import com.echo.dotmart.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/dotmartAdmin/api/admin")
@CrossOrigin(origins = "*")
public class AdminAuthController {

    @Autowired
    private AdminUserRepository adminUserRepository;

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, String> req) {
        String username = req.getOrDefault("username", "");
        String password = req.getOrDefault("password", "");

        AdminUserEntity user = adminUserRepository.findByUsernameAndPassword(username, password)
                .orElse(null);

        if (user != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("token", UUID.randomUUID().toString());

            Map<String, Object> userData = new HashMap<>();
            userData.put("id", user.getId());
            userData.put("username", user.getUsername());
            userData.put("role", user.getRole());
            data.put("user", userData);

            return ApiResponse.success("登录成功", data);
        }
        return ApiResponse.error("账号或密码错误");
    }
}