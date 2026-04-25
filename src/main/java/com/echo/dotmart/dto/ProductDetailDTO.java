package com.echo.dotmart.dto;

import com.echo.dotmart.entity.Product;
import com.echo.dotmart.entity.ProductImage;
import com.echo.dotmart.entity.ProductSpec;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
public class ProductDetailDTO {
    // 基础字段
    private Long id;
    private String title;
    private String subTitle;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private boolean inStock;
    private String image; // 主图

    // 评分
    private double rating = 0.0;
    private int reviews = 0;

    // 图片数组 (List<String>)
    private List<String> images = new ArrayList<>();

    // 详情对象 (嵌套结构)
    private Map<String, Object> details = new HashMap<>();

    // 静态转换方法：Entity -> DTO
    public static ProductDetailDTO fromEntity(Product p) {
        ProductDetailDTO dto = new ProductDetailDTO();
        dto.setId(p.getProductId());
        dto.setTitle(p.getTitle());
        dto.setSubTitle(p.getSubTitle());
        dto.setPrice(p.getPrice());
        dto.setOriginalPrice(p.getOriginalPrice());
        dto.setStock(p.getStockQuantity());
        dto.setInStock(p.getStockQuantity() != null && p.getStockQuantity() > 0);
        dto.setImage(p.getMainImageUrl());

        // 处理轮播图
        List<String> imgUrls = p.getImages().stream()
                .map(ProductImage::getImageUrl)
                .collect(Collectors.toList());
        // 如果没有轮播图，把主图放进去
        if (imgUrls.isEmpty() && p.getMainImageUrl() != null) {
            imgUrls.add(p.getMainImageUrl());
        }
        dto.setImages(imgUrls);

        // 构建 details 嵌套对象
        Map<String, Object> detailMap = new HashMap<>();
        detailMap.put("description", p.getDescription() != null ? p.getDescription() : "<p>暂无详细描述</p>");
        detailMap.put("shipping", p.getShippingInfo() != null ? p.getShippingInfo() : "以结账页面显示为准");
        detailMap.put("qaCount", 0); // 暂时占位

        // 规格参数 List<Map<name, value>>
        List<Map<String, String>> specsList = p.getSpecs().stream().map(spec -> {
            Map<String, String> s = new HashMap<>();
            s.put("name", spec.getSpecName());
            s.put("value", spec.getSpecValue());
            return s;
        }).collect(Collectors.toList());
        detailMap.put("specifications", specsList);

        dto.setDetails(detailMap);

        return dto;
    }
}