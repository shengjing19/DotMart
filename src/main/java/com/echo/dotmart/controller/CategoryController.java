package com.echo.dotmart.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.entity.Category;
import com.echo.dotmart.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 获取分类树
     */
    @GetMapping
    public ApiResponse<List<Category>> getCategories() {
        List<Category> tree = categoryService.getCategoryTree();
        return ApiResponse.success(tree);
    }
}