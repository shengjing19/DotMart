package com.echo.dotmart.exception;

/**
 * 自定义库存不足异常
 * 用于在订单结算 (Checkout) 过程中，发现商品库存小于购买数量时抛出。
 * 触发此异常会自动回滚 Spring 事务，确保不会出现超卖现象。
 * by shengjing19(Hisx12123)
 * 2026/2/20
 */
public class OutOfStockException extends RuntimeException {
    public OutOfStockException(String message) {
        super(message);
    }
}