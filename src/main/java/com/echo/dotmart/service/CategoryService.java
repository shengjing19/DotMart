package com.echo.dotmart.service;

import com.echo.dotmart.entity.Category;
import com.echo.dotmart.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Category> getCategoryTree() {
        // 获取所有分类 (已排序)
        List<Category> all = categoryRepository.findAllByOrderBySortOrderAsc();

        // 按 parentId 分组 (Map<ParentId, List<Children>>)
        Map<Integer, List<Category>> childrenMap = all.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(Category::getParentId));

        // 找出所有一级分类，并填充子分类
        return all.stream()
                .filter(c -> c.getParentId() == null)
                .peek(c -> c.setSubCategories(childrenMap.getOrDefault(c.getCategoryId(), new ArrayList<>())))
                .collect(Collectors.toList());
    }
}