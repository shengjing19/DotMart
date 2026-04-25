package com.echo.dotmart.dotmartAdmin.repository;

import com.echo.dotmart.dotmartAdmin.entity.AdminUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

public interface AdminManageUserRepository extends JpaRepository<AdminUserEntity, Integer> {

    // ================== 查询列表 ==================
    @Query(value = "SELECT admin_id as id, username, '管理员' as extraInfo, '-' as email, role, 'active' as status, 'admin' as type FROM admin_users", nativeQuery = true)
    List<Map<String, Object>> getAdmins();

    @Query(value = "SELECT cs_id as id, name as username, CONCAT('工号: ', work_id) as extraInfo, email, '客服' as role, status, 'cs' as type FROM customer_services", nativeQuery = true)
    List<Map<String, Object>> getCustomerServices();

    @Query(value = "SELECT user_id as id, COALESCE(full_name, email) as username, level as extraInfo, email, '会员' as role, CASE WHEN is_banned = 1 THEN 'banned' ELSE 'active' END as status, 'member' as type FROM users", nativeQuery = true)
    List<Map<String, Object>> getMembers();


    // ================== 新增用户 ==================
    @Modifying @Transactional
    @Query(value = "INSERT INTO customer_services (name, work_id, password, email, status) VALUES (:name, :workId, :password, :email, 'offline')", nativeQuery = true)
    int addCS(@Param("name") String name, @Param("workId") String workId, @Param("password") String password, @Param("email") String email);

    @Modifying @Transactional
    @Query(value = "INSERT INTO admin_users (username, password, role) VALUES (:username, :password, :role)", nativeQuery = true)
    int addAdmin(@Param("username") String username, @Param("password") String password, @Param("role") String role);


    // ================== 修改用户信息 ==================
    @Modifying @Transactional
    @Query(value = "UPDATE admin_users SET username = :username, password = COALESCE(:password, password) WHERE admin_id = :id", nativeQuery = true)
    int updateAdmin(@Param("id") Long id, @Param("username") String username, @Param("password") String password);

    @Modifying @Transactional
    @Query(value = "UPDATE customer_services SET name = :username, password = COALESCE(:password, password) WHERE cs_id = :id", nativeQuery = true)
    int updateCS(@Param("id") Long id, @Param("username") String username, @Param("password") String password);

    @Modifying @Transactional
    @Query(value = "UPDATE users SET full_name = :username, password_hash = COALESCE(:password, password_hash) WHERE user_id = :id", nativeQuery = true)
    int updateMember(@Param("id") Long id, @Param("username") String username, @Param("password") String password);


    // ================== 删除与封禁 ==================
    @Modifying @Transactional
    @Query(value = "UPDATE users SET is_banned = :isBanned WHERE user_id = :userId", nativeQuery = true)
    int toggleMemberBan(@Param("userId") Long userId, @Param("isBanned") int isBanned);

    @Modifying @Transactional
    @Query(value = "DELETE FROM customer_services WHERE cs_id = :csId", nativeQuery = true)
    int deleteCS(@Param("csId") Long csId);

    @Modifying @Transactional
    @Query(value = "DELETE FROM users WHERE user_id = :userId", nativeQuery = true)
    int deleteMember(@Param("userId") Long userId);
}