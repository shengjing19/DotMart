package com.echo.dotmart.task;

import com.echo.dotmart.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 订单超时定时任务
 * by shengjing19(Hisx12123)
 * 2026/2/21
 */
@Component
public class OrderTimeoutTask {

    @Autowired
    private OrderService orderService;

    // 每 60 秒 (60000毫秒) 执行一次巡逻
    @Scheduled(fixedRate = 60000)
    public void checkTimeoutOrders() {
        orderService.autoCancelExpiredOrders();
    }
}