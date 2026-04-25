package com.echo.dotmart.repository;

import com.echo.dotmart.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
/**
 * 用户收货地址数据仓库 (Address Repository)
 * 功能：
 * 负责 `user_addresses` 表的基础 CRUD 数据库交互。
 * 提供按用户查询地址列表的功能，并确保“默认地址”始终排在列表首位。
 * 提供一键清除用户所有默认地址状态的方法，用于在设置新默认地址时保证状态的唯一性（互斥操作）。
 * by shengjing19(Hisx12123)
 * 2026/2/22
 */
public interface AddressRepository extends JpaRepository<Address, Long> {
    // 获取用户地址，按是否默认降序、ID升序排列
    List<Address> findByUserUserIdOrderByIsDefaultDescIdAsc(Long userId);

    // 一键清除用户的所有默认地址标记
    @Modifying
    @Query("UPDATE Address a SET a.isDefault = false WHERE a.user.userId = :userId")
    void clearDefaultByUserId(@Param("userId") Long userId);
}