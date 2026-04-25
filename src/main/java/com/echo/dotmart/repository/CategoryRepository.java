package com.echo.dotmart.repository;

import com.echo.dotmart.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    // 自动按 sort_order 排序
    List<Category> findAllByOrderBySortOrderAsc();
}