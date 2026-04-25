package com.echo.dotmart.service;

import com.echo.dotmart.dto.OrderDTO;
import com.echo.dotmart.entity.*;
import com.echo.dotmart.exception.OutOfStockException;
import com.echo.dotmart.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单核心业务服务 (Order Service)
 * 功能：
 * 结算 (Checkout)：检查库存 -> 扣减库存 -> 创建订单 -> 转移购物车数据 -> 清空购物车。
 * 处理取消订单、超时自动作废以及优惠券应用。
 * 组装订单详情并生成模拟的物流轨迹。
 * by shengjing19(Hisx12123)
 * 2026/2/21
 */
@Service
public class OrderService {
    
    @Autowired private OrderRepository orderRepository;
    @Autowired private CartItemRepository cartItemRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private CouponRepository couponRepository;
    // 注入售后表仓库
    @Autowired private ReturnRequestRepository returnRequestRepository;


    /**
     * 执行结算，创建订单 (核心事务)
     */
    @Transactional(rollbackFor = Exception.class)
    public Order checkout(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<CartItem> cartItems = cartItemRepository.findByUserUserId(user.getUserId());
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderNumber(generateOrderNumber());
        order.setExpiresAt(LocalDateTime.now().plusMinutes(10)); // 30分钟支付有效期
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            int qty = cartItem.getQuantity();

            // 安全扣减库存 (防超卖)
            int updated = productRepository.reduceStock(product.getProductId(), qty);
            if (updated == 0) {
                // 库存不足，抛出异常，Spring会自动回滚整个事务
                throw new OutOfStockException("商品 [" + product.getTitle() + "] 库存不足");
            }

            // 构建订单项快照
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(qty);
            orderItem.setPrice(product.getPrice());                     // 订单价格
            orderItem.setProductTitleSnapshot(product.getTitle());      // 订单商品名称
            order.getItems().add(orderItem);

            // 累计金额
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(qty)));
        }

        order.setTotalAmount(total);
        orderRepository.save(order);

        // 清空购物车
        cartItemRepository.deleteAllByUserUserId(user.getUserId());

        return order;
    }

    /**
     * 处理订单的优惠券 (应用/移除)
     * 自动重新计算原价，防止多次修改导致金额错误
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> handleCoupon(String action, String userEmail, Long orderId, String couponId) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("用户不存在"));
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("订单不存在"));

        if (!"pending_payment".equals(order.getStatus()) || !order.getUser().getUserId().equals(user.getUserId())) {
            throw new RuntimeException("订单状态不可修改");
        }

        // 重新计算原价 (不管当前是多少钱，都通过快照里的商品单价×数量重新算一次最准确的原价)
        BigDecimal originalTotal = order.getItems().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new HashMap<>();

        if ("remove".equals(action)) {
            // 如果之前有券，释放掉
            if (order.getCouponId() != null) {
                couponRepository.updateUserCouponStatus(user.getUserId(), order.getCouponId(), "unused");
            }
            order.setTotalAmount(originalTotal);
            order.setCouponId(null);
            order.setDiscountAmount(BigDecimal.ZERO);
            orderRepository.save(order);

            result.put("newTotal", originalTotal);
            return result;

        } else if ("apply".equals(action)) {
            // 检查券状态
            String status = couponRepository.getUserCouponStatus(user.getUserId(), couponId);
            if (!"unused".equals(status)) {
                throw new RuntimeException("优惠券不存在、已使用或已过期");
            }

            Coupon coupon = couponRepository.findById(couponId).orElseThrow(() -> new RuntimeException("优惠券无效"));

            // 如果订单之前用过别的券，先把它释放回 unused
            if (order.getCouponId() != null && !order.getCouponId().equals(couponId)) {
                couponRepository.updateUserCouponStatus(user.getUserId(), order.getCouponId(), "unused");
            }

            // 计算折扣金额
            BigDecimal discount = BigDecimal.ZERO;
            if ("fixed".equals(coupon.getType())) {
                discount = coupon.getValue();
            } else if ("percent".equals(coupon.getType())) {
                // 如果是 80 (代表8折)，计算打折后的价格，再用原价减去
                BigDecimal finalPrice = originalTotal.multiply(coupon.getValue())
                        .divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
                discount = originalTotal.subtract(finalPrice);
            }

            // 防止折扣大于原价出现负数
            if (discount.compareTo(originalTotal) > 0) discount = originalTotal;
            BigDecimal finalTotal = originalTotal.subtract(discount);

            // 扣减新券、更新订单
            couponRepository.updateUserCouponStatus(user.getUserId(), couponId, "used");
            order.setTotalAmount(finalTotal);
            order.setCouponId(couponId);
            order.setDiscountAmount(discount);
            orderRepository.save(order);

            result.put("newTotal", finalTotal);
            return result;
        }
        throw new RuntimeException("未知操作");
    }

    /**
     * 获取用户历史订单
     */
    public List<OrderDTO> getUserOrders(String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("用户不存在"));
        List<Order> orders = orderRepository.findByUserUserIdOrderByCreatedAtDesc(user.getUserId());

        return orders.stream().map(order -> {
            OrderDTO dto = OrderDTO.fromEntity(order);

            // 查询并装配该订单的最新售后状态
            ReturnRequest rr = returnRequestRepository.findTopByOrderIdOrderByCreatedAtDesc(order.getOrderId());
            if (rr != null) {
                dto.setReturnStatus(rr.getStatus()); // requested, approved, returning 等
            }

            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * 获取订单详情及物流
     */
    public OrderDTO getOrderStatus(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) return null;

        OrderDTO dto = OrderDTO.fromEntity(order);

        // 生成模拟物流信息
        List<Map<String, String>> logs = new ArrayList<>();
        String status = order.getStatus();
        if ("shipped".equals(status) || "completed".equals(status)) {
            logs.add(createLog("山东省济南市", "顺丰速运 已收取快件"));
            logs.add(createLog("山东省济南市", "快件已发往 【郑州转运中心】"));
        }
        if ("completed".equals(status)) {
            logs.add(createLog("河南省郑州市", "已签收，感谢使用顺丰速运"));
        }
        dto.setTrackingLogs(logs);

        // 检查超时作废
        if (dto.getRemainingSeconds() <= 0 && "pending_payment".equals(status)) {
            dto.setStatus("timeout");
        }

        return dto;
    }

    /**
     * 取消订单并释放库存
     */
    @Transactional
    public boolean cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null && "pending_payment".equals(order.getStatus())) {
            order.setStatus("cancelled");
            // 归还库存
            for (OrderItem item : order.getItems()) {
                productRepository.increaseStock(item.getProduct().getProductId(), item.getQuantity());
            }
            orderRepository.save(order);
            return true;
        }
        return false;
    }

    /**
     * 系统自动执行：扫描并作废超时订单，归还库存与优惠券
     */
    @Transactional(rollbackFor = Exception.class)
    public void autoCancelExpiredOrders() {
        // 查找所有超过 expiresAt 时间，但依然是 pending_payment 状态的订单
        List<Order> expiredOrders = orderRepository.findByStatusAndExpiresAtBefore("pending_payment", LocalDateTime.now());

        for (Order order : expiredOrders) {
            order.setStatus("timeout");

            // 归还商品库存
            for (OrderItem item : order.getItems()) {
                productRepository.increaseStock(item.getProduct().getProductId(), item.getQuantity());
            }

            // 归还优惠券 (如果有的话)
            if (order.getCouponId() != null) {
                couponRepository.updateUserCouponStatus(order.getUser().getUserId(), order.getCouponId(), "unused");
            }

            orderRepository.save(order);
            System.out.println("系统自动作废超时订单: " + order.getOrderNumber());
        }
    }

    // 生成订单号
    private String generateOrderNumber() {
        return "ORD" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }

    private Map<String, String> createLog(String loc, String msg) {
        Map<String, String> map = new HashMap<>();
        map.put("location", loc);
        map.put("message", msg);
        map.put("time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM-dd HH:mm")));
        return map;
    }


}