package com.echo.dotmart.dotmartCS.repository;

import com.echo.dotmart.dotmartCS.entity.CustomerServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CSRepository extends JpaRepository<CustomerServiceEntity, Long> {

    // 根据工号和密码验证登录
    Optional<CustomerServiceEntity> findByWorkIdAndPassword(String workId, String password);

    // 更新客服状态
    @Modifying
    @Query("UPDATE CustomerServiceEntity c SET c.status = :status WHERE c.csId = :csId")
    int updateStatus(@Param("csId") Long csId, @Param("status") String status);

    // 随机获取一个在线(online)的客服
    @Query(value = "SELECT * FROM customer_services WHERE status = 'online' ORDER BY RAND() LIMIT 1", nativeQuery = true)
    CustomerServiceEntity findRandomOnlineCS();
}