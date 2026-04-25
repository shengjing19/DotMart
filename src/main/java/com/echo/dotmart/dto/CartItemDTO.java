package com.echo.dotmart.dto;

import com.echo.dotmart.entity.CartItem;
import com.echo.dotmart.entity.Product;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 购物车展示对象 (Response DTO)
 * 扁平化数据结构，将 CartItem 和 Product 的信息合并。
 * 确保前端拿到的是商品实时的名称、价格和库存，而不是加购时的历史快照。
 * by shengjing19(Hisx12123)
 * 2026/2/19
 */
@Data
public class CartItemDTO {
    private Long productId;
    private String productTitle;
    private String productImage;
    private BigDecimal productPrice;
    private Integer productStock;
    private Integer quantity;

    // 静态工厂方法，负责将 Entity 拆解映射
    public static CartItemDTO fromEntity(CartItem cartItem) {
        CartItemDTO dto = new CartItemDTO();
        Product p = cartItem.getProduct();

        dto.setProductId(p.getProductId());
        dto.setProductTitle(p.getTitle());
        dto.setProductImage(p.getMainImageUrl());
        dto.setProductPrice(p.getPrice());
        dto.setProductStock(p.getStockQuantity());
        dto.setQuantity(cartItem.getQuantity());

        return dto;
    }
}