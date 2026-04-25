package com.echo.dotmart.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.entity.Address;
import com.echo.dotmart.entity.PaymentCard;
import com.echo.dotmart.service.CheckoutProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 结算资料及支付控制器 (Checkout Controller)
 * 整合地址簿、银行卡包、优惠券兑换及最终支付动作。
 * by shengjing19(Hisx12123)
 * 2026/2/22
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CheckoutController {

    @Autowired private CheckoutProfileService profileService;

    // ----------- 地址 API -----------
    @GetMapping("/address")
    public ApiResponse<List<Address>> getAddresses(@RequestParam String userEmail) {
        return ApiResponse.successList(profileService.getAddresses(userEmail));
    }

    @PostMapping("/address")
    public ApiResponse<Boolean> handleAddress(@RequestBody Map<String, Object> req) {
        String action = (String) req.get("action");
        String email = (String) req.get("userEmail");

        try {
            if ("delete".equals(action)) {
                profileService.deleteAddress(Long.valueOf(req.get("id").toString()), email);
            } else {
                // 新增或更新
                Address addr = new Address();
                if (req.get("id") != null && !req.get("id").toString().isEmpty()) {
                    addr.setId(Long.valueOf(req.get("id").toString()));
                }
                addr.setName((String) req.get("name"));
                addr.setStreet((String) req.get("street"));
                addr.setCity((String) req.get("city"));
                addr.setDistrict((String) req.get("district"));
                addr.setState((String) req.get("state"));
                addr.setZip((String) req.get("zip"));
                addr.setPhone((String) req.get("phone"));
                addr.setLabel((String) req.get("label"));

                // 兼容布尔值
                Object isDef = req.get("isDefault");
                addr.setIsDefault(isDef != null && Boolean.parseBoolean(isDef.toString()));

                profileService.saveAddress(email, addr);
            }
            return ApiResponse.success("操作成功", true);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // ----------- 银行卡 API -----------
    @GetMapping("/payment")
    public ApiResponse<List<PaymentCard>> getCards(@RequestParam String userEmail) {
        return ApiResponse.successList(profileService.getCards(userEmail));
    }

    @PostMapping("/payment")
    public ApiResponse<Boolean> handlePayment(@RequestBody Map<String, Object> req) {
        String action = (String) req.get("action");
        String email = (String) req.get("userEmail");

        try {
            // Action 动作路由判断
            if ("delete".equals(action)) {
                // 处理删除
                Long cardId = Long.valueOf(req.get("cardId").toString());
                profileService.deleteCard(cardId, email);
                return ApiResponse.success("删除成功", true);

            } else if ("setDefault".equals(action)) {
                // 处理设为默认
                Long cardId = Long.valueOf(req.get("cardId").toString());
                profileService.setDefaultCard(cardId, email);
                return ApiResponse.success("设置成功", true);

            } else {
                // 处理添加新卡 (add)
                PaymentCard card = new PaymentCard();
                card.setFullCardNumber((String) req.get("number"));
                card.setExpiry((String) req.get("expiry"));
                card.setName((String) req.get("name"));
                card.setPersonalId((String) req.get("ID"));

                Object isDef = req.get("isDefault");
                card.setIsDefault(isDef != null && Boolean.parseBoolean(isDef.toString()));

                profileService.saveCard(email, card);
                return ApiResponse.success("添加成功", true);
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    // ----------- 优惠券 API -----------
    @GetMapping("/coupons")
    public ApiResponse<List<Map<String, Object>>> getCoupons(@RequestParam String userEmail) {
        return ApiResponse.successList(profileService.getUserCoupons(userEmail));
    }

    @PostMapping("/coupons")
    public ApiResponse<Boolean> redeemCoupon(@RequestBody Map<String, String> req) {
        int status = profileService.redeemCoupon(req.get("userEmail"), req.get("code"));

        if (status == 0) return ApiResponse.success("兑换成功", true);

        String msg = switch (status) {
            case 1 -> "您已经领取过该优惠券";
            case 2 -> "该优惠券已被抢光";
            case 4 -> "无效的优惠券代码";
            case 5 -> "该优惠券已过期";
            default -> "系统错误";
        };
        return ApiResponse.error(msg);
    }

    // ----------- 支付 API -----------
    @PostMapping("/payment/process")
    public ApiResponse<Map<String, Object>> processPayment(@RequestBody Map<String, Object> req) {
        Long orderId = Long.valueOf(req.get("orderId").toString());
        String email = (String) req.get("userEmail");

        // 从 extraData 中提取 password 和选中的地址
        String password = null;
        Long addressId = null;

        if (req.get("extraData") instanceof Map) {
            Map<?, ?> extra = (Map<?, ?>) req.get("extraData");
            password = (String) extra.get("password");

            if (extra.get("addressId") != null && !extra.get("addressId").toString().isEmpty()) {
                addressId = Long.valueOf(extra.get("addressId").toString());
            }

        }

        Map<String, Object> res = profileService.processPayment(orderId, email, password,addressId);

        if (Boolean.TRUE.equals(res.get("success"))) {
            return ApiResponse.success("支付成功", res);
        } else {
            // 如果是因为密码错误，需要给前端传 errorType
            ApiResponse<Map<String, Object>> errorRes = ApiResponse.error((String) res.get("message"));
            if (res.containsKey("errorType")) {
                Map<String, Object> errData = new HashMap<>();
                errData.put("errorType", res.get("errorType"));
                errorRes.setData(errData);
            }
            return errorRes;
        }
    }
}