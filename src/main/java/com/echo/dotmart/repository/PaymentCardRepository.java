package com.echo.dotmart.repository;

import com.echo.dotmart.entity.PaymentCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

/**
 * 用户银行卡数据仓库 (Payment Card Repository)
 * 功能：
 * 负责 `user_payments` 表的基础 CRUD 数据库交互。
 * 按用户查询已绑定银行卡列表的功能，并按“默认卡优先、最新绑定优先”进行排序。
 * 提供一键重置用户所有默认卡片状态的方法，确保同一时间只有一张卡被设为默认支付方式。
 * by shengjing19(Hisx12123)
 * 2026/2/22
 */
public interface PaymentCardRepository extends JpaRepository<PaymentCard, Long> {
    List<PaymentCard> findByUserUserIdOrderByIsDefaultDescIdDesc(Long userId);

    @Modifying
    @Query("UPDATE PaymentCard p SET p.isDefault = false WHERE p.user.userId = :userId")
    void clearDefaultByUserId(@Param("userId") Long userId);
}