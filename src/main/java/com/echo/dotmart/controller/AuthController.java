package com.echo.dotmart.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.dto.LoginRequest;
import com.echo.dotmart.dto.UserDTO;
import com.echo.dotmart.entity.User;
import com.echo.dotmart.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // 允许前端跨域
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 检查邮箱
     */
    @PostMapping("/checkEmail")
    public ApiResponse<Map<String, Object>> checkEmail(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        User user = userService.getUserByEmail(email);

        Map<String, Object> data = new HashMap<>();
        if (user != null) {
            data.put("exists", true);
            data.put("name", user.getFullName());
        } else {
            data.put("exists", false);
        }
        return ApiResponse.success(data);
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public ApiResponse<UserDTO> register(@RequestBody LoginRequest request) {
        if (request.getEmail() == null || !request.getEmail().contains("@")) {
            return ApiResponse.error("邮箱格式不正确");
        }
        if (request.getPassword() == null || request.getPassword().length() < 6) {
            return ApiResponse.error("密码至少需要6位");
        }

        try {
            User newUser = userService.register(request.getEmail(), request.getPassword());
            return ApiResponse.success("注册成功", UserDTO.fromEntity(newUser));
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 登录
     */
    @PostMapping("/login")
    public ApiResponse<UserDTO> login(@RequestBody LoginRequest request) {
        User user = userService.login(request.getEmail(), request.getPassword());

        if (user != null) {
            return ApiResponse.success("登录成功", UserDTO.fromEntity(user));
        } else {
            return ApiResponse.error("邮箱或密码错误");
        }
    }
}