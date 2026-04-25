package com.echo.dotmart.dotmartAdmin.controller;

import com.echo.dotmart.dotmartAdmin.entity.AdminCategoryEntity;
import com.echo.dotmart.dotmartAdmin.repository.AdminCategoryRepository;
import com.echo.dotmart.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dotmartAdmin/api/admin/categories")
@CrossOrigin(origins = "*")
public class AdminCategoryController {

    @Autowired
    private AdminCategoryRepository categoryRepository;

    @GetMapping
    public ApiResponse<List<AdminCategoryEntity>> getAll() {
        return ApiResponse.successList(categoryRepository.findAllByOrderByParentIdAscSortOrderAscCategoryIdAsc());
    }

    @PostMapping
    public ApiResponse<Boolean> handleAction(@RequestBody Map<String, Object> req) {
        String action = (String) req.get("action");

        try {
            if ("add".equals(action)) {
                AdminCategoryEntity c = new AdminCategoryEntity();
                c.setName((String) req.get("name"));
                if (req.get("parentId") != null) {
                    c.setParentId(Integer.valueOf(req.get("parentId").toString()));
                }
                categoryRepository.save(c);
                return ApiResponse.success("添加成功", true);

            } else if ("update".equals(action)) {
                Integer id = Integer.valueOf(req.get("id").toString());
                AdminCategoryEntity c = categoryRepository.findById(id).orElseThrow();
                c.setName((String) req.get("name"));
                categoryRepository.save(c);
                return ApiResponse.success("更新成功", true);

            } else if ("delete".equals(action)) {
                Integer id = Integer.valueOf(req.get("id").toString());
                if (categoryRepository.countByParentId(id) > 0) {
                    return ApiResponse.error("无法删除：该分类下还有子分类");
                }
                categoryRepository.deleteById(id);
                return ApiResponse.success("删除成功", true);
            }
            return ApiResponse.error("未知操作");
        } catch (Exception e) {
            return ApiResponse.error("操作失败: " + e.getMessage());
        }
    }
}