package com.echo.dotmart.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.dto.ProductDetailDTO;
import com.echo.dotmart.entity.Product;
import com.echo.dotmart.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 商品列表/搜索接口 
     * URL: /api/products?type=deals
     * URL: /api/products?type=category&categoryId=1
     * URL: /api/products?type=search&keyword=xxx
     */
    @GetMapping("/products")
    public ApiResponse<List<Product>> getProducts(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String keyword
    ) {
        List<Product> list;

        if ("deals".equals(type)) {
            list = productService.getDeals();
        } else if ("category".equals(type) && categoryId != null) {
            list = productService.getByCategory(categoryId);
        } else if ("search".equals(type) && keyword != null) {
            list = productService.search(keyword);
        } else {
            // 默认返回空列表
            return ApiResponse.successList("No type specified");
        }

        return ApiResponse.successList(list);
    }

    /**
     * 商品详情接口
     * URL: /api/product/detail?id=1
     */
    @GetMapping("/product/detail")
    public ApiResponse<ProductDetailDTO> getProductDetail(@RequestParam Long id) {
        ProductDetailDTO dto = productService.getProductDetail(id);
        if (dto != null) {
            return ApiResponse.success(dto);
        } else {
            return ApiResponse.error("Product not found");
        }
    }
}