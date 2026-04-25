package com.echo.dotmart.dotmartAdmin.repository;

import com.echo.dotmart.dotmartAdmin.entity.AdminCouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

public interface AdminCouponRepository extends JpaRepository<AdminCouponEntity, String> {
    List<AdminCouponEntity> findAllByOrderByCreatedAtDesc();

    @Modifying
    @Transactional
    @Query("UPDATE AdminCouponEntity c SET c.status = :status WHERE c.couponId = :id")
    int updateStatus(@Param("id") String id, @Param("status") String status);
}