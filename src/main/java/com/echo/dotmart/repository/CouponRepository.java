package com.echo.dotmart.repository;

import com.echo.dotmart.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Map;

/**
 * 优惠券与用户资产数据仓库 (Coupon Repository)
 * 功能：
 * 负责 `coupons` (优惠券主表) 以及 `user_coupons` (用户领取记录表) 的复杂交互。
 * 提供多表联查能力，获取指定用户当前拥有的所有优惠券详情。
 * 提供防重发校验，通过统计关联表记录来判断用户是否已经领取过指定优惠券。
 * 执行安全的原子化操作：在领取时同步完成“扣减优惠券剩余库存”与“新增用户领取记录”。
 * by shengjing19(Hisx12123)
 * 2026/2/22
 */
public interface CouponRepository extends JpaRepository<Coupon, String> {

    // 连表查询用户拥有的优惠券 (返回 Map 方便直接发给前端)
    @Query(value = "SELECT c.coupon_id as id, c.name, c.type, c.value, c.expiry_date as expiry, uc.status as status " +
            "FROM coupons c JOIN user_coupons uc ON c.coupon_id = uc.coupon_id " +
            "WHERE uc.user_id = ?1 ORDER BY uc.redeemed_at DESC", nativeQuery = true)
    List<Map<String, Object>> findUserCoupons(Long userId);

    // 检查是否已领取
    @Query(value = "SELECT COUNT(*) FROM user_coupons WHERE user_id = ?1 AND coupon_id = ?2", nativeQuery = true)
    int checkUserCouponExists(Long userId, String couponId);

    // 插入领取记录
    @Modifying
    @Query(value = "INSERT INTO user_coupons (user_id, coupon_id) VALUES (?1, ?2)", nativeQuery = true)
    void insertUserCoupon(Long userId, String couponId);

    // 扣减库存
    @Modifying
    @Query("UPDATE Coupon c SET c.used = c.used + 1 " +
            "WHERE c.id = :couponId AND c.used < c.total")
    int decrementCouponStock(@Param("couponId") String couponId);

    // 获取用户领取的优惠券状态
    @Query(value = "SELECT status FROM user_coupons " +
            "WHERE user_id = ?1 AND coupon_id = ?2", nativeQuery = true)
    String getUserCouponStatus(Long userId, String couponId);

    // 更新用户领取的优惠券状态 (used / unused)
    @Modifying
    @Query(value = "UPDATE user_coupons SET status = ?3 " +
            "WHERE user_id = ?1 AND coupon_id = ?2", nativeQuery = true)
    void updateUserCouponStatus(Long userId, String couponId, String status);
}