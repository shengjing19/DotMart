package com.echo.dotmart.dotmartAdmin.repository;

import com.echo.dotmart.dotmartAdmin.entity.AdminCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdminCategoryRepository extends JpaRepository<AdminCategoryEntity, Integer> {
    // 按照老代码逻辑，严格排序
    List<AdminCategoryEntity> findAllByOrderByParentIdAscSortOrderAscCategoryIdAsc();

    // 统计子分类数量 (用于删除前校验)
    int countByParentId(Integer parentId);
}