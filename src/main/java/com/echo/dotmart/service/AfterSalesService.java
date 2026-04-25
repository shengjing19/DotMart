package com.echo.dotmart.service;

import com.echo.dotmart.entity.Order;
import com.echo.dotmart.entity.ReturnRequest;
import com.echo.dotmart.entity.User;
import com.echo.dotmart.repository.OrderRepository;
import com.echo.dotmart.repository.ReturnRequestRepository;
import com.echo.dotmart.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.echo.dotmart.repository.ProductRepository;
import com.echo.dotmart.repository.CouponRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 售后服务层 (After Sales Service)
 * 处理订单售后及退货全生命周期的核心业务逻辑：
 * - 发起售后申请 (Create)：校验拦截重复请求，将选中商品快照打包为 JSON 固化落库。
 * - 取消售后申请 (Cancel)：处理用户主动撤销动作（仅限 requested 状态拦截）。
 * - 查询售后进度 (Status)：关联订单信息，动态组装前端所需的退货详情与进度流转。
 * - 提交退货物流 (Tracking)：驱动状态机至 'returning'，绑定快递公司与单号。
 * - 商家退货审核 (Complete)：处理商家收货及退款完成的最终流转闭环。
 * by shengjing19(Hisx12123)
 * 2026/2/24
 */
@Service
public class AfterSalesService {

    @Autowired private ReturnRequestRepository returnRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private OrderRepository orderRepo;

    // 新增注入 修复退货退款完成后商品库存和用户优惠券(如使用)不归还情况
    @Autowired private ProductRepository productRepository;
    @Autowired private CouponRepository couponRepository;

    // 创建退货申请
    @Transactional
    public void createRequest(Map<String, Object> req, String email) throws Exception {
        User user = userRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("用户不存在"));
        Long orderId = Long.valueOf(req.get("orderId").toString());

        if (returnRepo.countActiveRequests(orderId) > 0) {
            throw new RuntimeException("该订单已有正在处理的售后申请");
        }

        ReturnRequest rr = new ReturnRequest();
        rr.setUserId(user.getUserId());
        rr.setOrderId(orderId);

        // 将前端传来的商品数组重新转为 JSON 字符串保存
        ObjectMapper mapper = new ObjectMapper();
        rr.setItemsJson(mapper.writeValueAsString(req.get("items")));

        rr.setReason((String) req.get("reason"));
        rr.setComment((String) req.get("comment"));
        rr.setRefundMethod((String) req.get("refundMethod"));
        rr.setRefundAmount(new BigDecimal(req.get("refundAmount").toString()));
        rr.setStatus("requested");
        rr.setCreatedAt(LocalDateTime.now());

        returnRepo.save(rr);
    }

    // 取消申请
    @Transactional
    public boolean cancelRequest(Long orderId, String email) {
        User user = userRepo.findByEmail(email).orElse(null);
        if (user != null) {
            return returnRepo.cancelRequest(orderId, user.getUserId()) > 0;
        }
        return false;
    }

    // 获取申请详情 (带订单号装配)
    public ReturnRequest getStatus(Long orderId) {
        ReturnRequest rr = returnRepo.findTopByOrderIdOrderByCreatedAtDesc(orderId);
        if (rr != null) {
            Order order = orderRepo.findById(orderId).orElse(null);
            if (order != null) {
                rr.setOrderNumber(order.getOrderNumber()); // 装配前端需要的订单号
            }
        }
        return rr;
    }

    // 提交退货物流
    @Transactional
    public boolean submitTracking(Long orderId, String courier, String number) {
        return returnRepo.updateTrackingInfo(orderId, courier, number) > 0;
    }

    /**
     * 商家一键完成退货 (核心闭环：退款 + 退库存 + 退优惠券)
     */
    @Transactional(rollbackFor = Exception.class) // 必须加事务，保证一损俱损
    public boolean completeReturn(Long orderId) {
        // 获取退货单和关联订单
        ReturnRequest rr = returnRepo.findTopByOrderIdOrderByCreatedAtDesc(orderId);
        if (rr == null) return false;

        Order order = orderRepo.findById(orderId).orElse(null);
        if (order == null) return false;

        // 更新退货单状态为 completed
        int updated = returnRepo.completeReturn(orderId);

        if (updated > 0) {
            // 解析 itemsJson，精准归还对应商品的库存
            try {
                ObjectMapper mapper = new ObjectMapper();
                // 将 JSON 字符串反序列化为 List<Map> 结构
                List<Map<String, Object>> returnItems = mapper.readValue(
                        rr.getItemsJson(),
                        new TypeReference<List<Map<String, Object>>>(){}
                );

                for (Map<String, Object> item : returnItems) {
                    Long productId = Long.valueOf(item.get("productId").toString());
                    Integer quantity = Integer.valueOf(item.get("quantity").toString());

                    // 动态增加商品库存 (调用之前写好的方法)
                    productRepository.increaseStock(productId, quantity);
                }
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("解析退货商品数据失败，回滚操作");
            }

            // 归还优惠券 (如果该订单使用了优惠券)
            if (order.getCouponId() != null) {
                // 将优惠券状态重置为 unused，用户可以再次使用
                couponRepository.updateUserCouponStatus(
                        order.getUser().getUserId(),
                        order.getCouponId(),
                        "unused"
                );

                // 解绑订单上的优惠券，防止未来发生二次退款导致重复退券
                order.setCouponId(null);
                orderRepo.save(order);
            }
            return true;
        }
        return false;
    }
}