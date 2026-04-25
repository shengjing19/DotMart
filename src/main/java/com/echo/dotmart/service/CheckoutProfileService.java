package com.echo.dotmart.service;

import com.echo.dotmart.entity.*;
import com.echo.dotmart.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 结算资料服务 (Checkout Profile Service)
 * 将地址、银行卡、券合并管理
 * 功能:
 * 管理用户收货地址 (保证唯一默认地址)
 * 管理用户银行卡 (包含简单的身份证正则校验)
 * 优惠券的防重发领取逻辑
 * 模拟调用第三方银行接口完成订单支付流转
 * by shengjing19(Hisx12123)
 * 2026/2/22
 */
@Service
public class CheckoutProfileService {

    @Autowired private AddressRepository addressRepository;
    @Autowired private PaymentCardRepository paymentCardRepository;
    @Autowired private CouponRepository couponRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private OrderRepository orderRepository;

    // ================== 地址管理 ==================
    //获得本人所有地址
    public List<Address> getAddresses(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        return user != null ? addressRepository.findByUserUserIdOrderByIsDefaultDescIdAsc(user.getUserId()) : List.of();
    }

    // 保存地址
    @Transactional
    public Address saveAddress(String email, Address addr) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
        addr.setUser(user);

        // 如果设为默认，先清空其他默认
        if (Boolean.TRUE.equals(addr.getIsDefault())) {
            addressRepository.clearDefaultByUserId(user.getUserId());
        }
        return addressRepository.save(addr);
    }

    // 删除地址
    @Transactional
    public void deleteAddress(Long id, String email) {
        // 安全起见，必须匹配用户才能删除
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            addressRepository.findById(id).ifPresent(addr -> {
                if (addr.getUser().getUserId().equals(user.getUserId())) {
                    addressRepository.delete(addr);
                }
            });
        }
    }

    // ================== 银行卡管理 ==================
    // 获取本人所有卡
    public List<PaymentCard> getCards(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        return user != null ? paymentCardRepository.findByUserUserIdOrderByIsDefaultDescIdDesc(user.getUserId()) : List.of();
    }

    // 保存卡
    @Transactional
    public PaymentCard saveCard(String email, PaymentCard card) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

        // 简单正则校验身份证 (15位或18位)
        if (card.getPersonalId() != null && !card.getPersonalId().matches("(^\\d{15}$)|(^\\d{18}$)|(^\\d{17}(\\d|X|x)$)")) {
            throw new RuntimeException("身份证号码格式不正确");
        }

        card.setUser(user);

        // 截取后4位
        if (card.getFullCardNumber() != null && card.getFullCardNumber().length() >= 4) {
            card.setLast4(card.getFullCardNumber().substring(card.getFullCardNumber().length() - 4));
        }

        if (Boolean.TRUE.equals(card.getIsDefault())) {
            paymentCardRepository.clearDefaultByUserId(user.getUserId());
        }
        return paymentCardRepository.save(card);
    }

    // 删除卡
    @Transactional
    public void deleteCard(Long cardId, String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            paymentCardRepository.findById(cardId).ifPresent(card -> {
                // 安全校验：只能删除自己的卡
                if (card.getUser().getUserId().equals(user.getUserId())) {
                    paymentCardRepository.delete(card);
                }
            });
        }
    }

    // 将卡设为默认
    @Transactional
    public void setDefaultCard(Long cardId, String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            // 先清空该用户所有的默认卡状态
            paymentCardRepository.clearDefaultByUserId(user.getUserId());

            // 将指定的卡设为默认
            paymentCardRepository.findById(cardId).ifPresent(card -> {
                if (card.getUser().getUserId().equals(user.getUserId())) {
                    card.setIsDefault(true);
                    paymentCardRepository.save(card);
                }
            });
        }
    }

    // ================== 优惠券管理 ==================
    // 获得本人所有优惠券
    public List<Map<String, Object>> getUserCoupons(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        return user != null ? couponRepository.findUserCoupons(user.getUserId()) : List.of();
    }

    //添加优惠券
    @Transactional
    public int redeemCoupon(String email, String couponId) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return -1;

        Coupon coupon = couponRepository.findById(couponId).orElse(null);
        if (coupon == null || !"active".equals(coupon.getStatus())) return 4; // 无效
        if (coupon.getExpiryDate() != null && coupon.getExpiryDate().isBefore(LocalDate.now())) return 5; // 过期

        if (couponRepository.checkUserCouponExists(user.getUserId(), couponId) > 0) return 1; // 已领取

        int updated = couponRepository.decrementCouponStock(couponId);
        if (updated == 0) return 2; // 被抢光

        couponRepository.insertUserCoupon(user.getUserId(), couponId);
        return 0; // 成功
    }

    // ================== 支付核心流转 ==================
    @Transactional
    public Map<String, Object> processPayment(Long orderId, String email, String password, Long addressId) {
        Map<String, Object> res = new HashMap<>();
        User user = userRepository.findByEmail(email).orElse(null);
        Order order = orderRepository.findById(orderId).orElse(null);

        if (user == null || order == null) {
            res.put("success", false);
            res.put("message", "无效的订单或用户");
            return res;
        }

        // 模拟密码校验 (假设密码就是邮箱前缀，或者任何非空值算通过)
        if (password == null || password.trim().isEmpty() || password.length() < 3) {
            res.put("success", false);
            res.put("errorType", "PASSWORD_ERROR");
            return res;
        }

        // 模拟调用银行接口 (这里用 Thread.sleep 模拟网络延迟)
        try {
            Thread.sleep(1000);
            // 如果真实环境，这里会用 RestTemplate 发送 POST 到银行 API
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 支付成功，更新订单状态
        order.setStatus("paid");
        order.setPaidAt(LocalDateTime.now()); // 记录支付时间

        // 优先使用用户选中的地址，防重兜底使用默认地址
        Address selectedAddress = null;

        // 如果前端传了明确的选中地址 ID，优先查这个！
        if (addressId != null) {
            selectedAddress = addressRepository.findById(addressId).orElse(null);
        }

        // 如果前端没传，或者传的ID在数据库被删了，才降级使用默认地址
        if (selectedAddress == null) {
            List<Address> addresses = addressRepository.findByUserUserIdOrderByIsDefaultDescIdAsc(user.getUserId());
            if (!addresses.isEmpty()) {
                selectedAddress = addresses.get(0);
            }
        }

        // 生成快照绑定在订单上
        if (selectedAddress != null) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                order.setShippingAddressJson(mapper.writeValueAsString(selectedAddress));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        orderRepository.save(order);


        orderRepository.save(order);
        res.put("success", true);
        return res;
    }
}