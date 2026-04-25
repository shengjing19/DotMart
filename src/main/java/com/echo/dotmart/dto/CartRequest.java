package com.echo.dotmart.dto;

import lombok.Data;

/**
 * 购物车操作请求对象 (Request DTO)
 * 接收前端统一的 POST 请求。
 * action 字段控制具体行为："add" (添加), "update" (修改数量), "remove" (删除)。
 * by shengjing19(Hisx12123)
 * 2026/2/19
 */
@Data
public class CartRequest {
    private String action; // add, update, remove
    private String userEmail;
    private Long productId;
    private Integer quantity;
}