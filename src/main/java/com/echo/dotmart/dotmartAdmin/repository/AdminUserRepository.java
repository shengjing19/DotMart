package com.echo.dotmart.dotmartAdmin.repository;

import com.echo.dotmart.dotmartAdmin.entity.AdminUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AdminUserRepository extends JpaRepository<AdminUserEntity, Integer> {
    Optional<AdminUserEntity> findByUsernameAndPassword(String username, String password);
}