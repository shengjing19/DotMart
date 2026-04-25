package com.echo.dotmart.service;

import com.echo.dotmart.dto.ProductDetailDTO;
import com.echo.dotmart.entity.Product;
import com.echo.dotmart.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    // 获取今日特惠
    public List<Product> getDeals() {
        return productRepository.findDeals();
    }

    // 按分类获取
    public List<Product> getByCategory(Integer categoryId) {
        return productRepository.findByCategory(categoryId);
    }

    // 搜索
    public List<Product> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }
        // 匹配 active 状态且包含关键字
        return productRepository.findByStatusAndTitleContainingOrDescriptionContainingOrderByCreatedAtDesc(
                "active", keyword, keyword);
    }

    // 获取详情 (返回 DTO)
    public ProductDetailDTO getProductDetail(Long id) {
        return productRepository.findById(id)
                .map(ProductDetailDTO::fromEntity) // 转换
                .orElse(null);
    }
}