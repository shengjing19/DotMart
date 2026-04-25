package com.echo.dotmart.dotmartAdmin.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.dotmartAdmin.repository.AdminManageUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dotmartAdmin/api/admin/users")
@CrossOrigin(origins = "*")
public class AdminUserController {

    @Autowired
    private AdminManageUserRepository userRepository;

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> getAllUsers() {
        List<Map<String, Object>> allUsers = new ArrayList<>();
        allUsers.addAll(userRepository.getAdmins());
        allUsers.addAll(userRepository.getCustomerServices());
        allUsers.addAll(userRepository.getMembers());
        return ApiResponse.successList(allUsers);
    }

    @PostMapping
    public ApiResponse<Boolean> handleAction(@RequestBody Map<String, Object> req) {
        String action = (String) req.get("action");

        try {
            // 优先处理“新增逻辑” (因为新增时没有 id 和 type)
            if ("add".equals(action)) {
                String role = (String) req.get("role");
                String username = (String) req.get("username");
                String password = (String) req.get("password");

                if ("客服".equals(role)) {
                    // 自动生成客服工号和虚拟邮箱
                    String workId = "CS" + (System.currentTimeMillis() % 10000);
                    String email = "cs_" + workId + "@dotmart.com";
                    userRepository.addCS(username, workId, password, email);
                    return ApiResponse.success("客服添加成功，工号为: " + workId, true);

                } else if ("普通会员".equals(role)) {
                    return ApiResponse.error("系统限制：为了安全，请让用户在商城前台自行注册会员");

                } else {
                    // 添加管理员或其他角色
                    userRepository.addAdmin(username, password, role);
                    return ApiResponse.success(role + " 添加成功", true);
                }
            }

            // 处理修改、删除、封禁等 (这些操作必须有 ID)
            if (req.get("id") == null) {
                return ApiResponse.error("操作失败：缺少必要参数 ID");
            }

            // 安全提取 id 和 type
            Long id = Long.valueOf(req.get("id").toString());
            String type = (String) req.get("type");

            if ("toggleBan".equals(action) && "member".equals(type)) {
                boolean currentBan = (Boolean) req.get("isBanned");
                userRepository.toggleMemberBan(id, currentBan ? 0 : 1);
                return ApiResponse.success("状态已更新", true);

            } else if ("delete".equals(action)) {
                if ("cs".equals(type)) userRepository.deleteCS(id);
                else if ("member".equals(type)) userRepository.deleteMember(id);
                else if ("admin".equals(type)) return ApiResponse.error("为防止系统瘫痪，暂不支持直接删除管理员");
                return ApiResponse.success("删除成功", true);

            } else if ("update".equals(action)) {
                String username = (String) req.get("username");
                String password = (String) req.get("password");
                // 如果前端传来的密码为空，转为 null，触发 SQL 的 COALESCE 保持原密码不变
                if (password != null && password.trim().isEmpty()) password = null;

                if ("admin".equals(type)) userRepository.updateAdmin(id, username, password);
                else if ("cs".equals(type)) userRepository.updateCS(id, username, password);
                else if ("member".equals(type)) userRepository.updateMember(id, username, password);

                return ApiResponse.success("用户信息更新成功", true);
            }

            return ApiResponse.error("未知操作");
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("操作失败: " + e.getMessage());
        }
    }
}