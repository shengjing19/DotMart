package com.echo.dotmart.dotmartCS.repository;

import com.echo.dotmart.dotmartCS.entity.ChatSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Map;

public interface CSChatSessionRepository extends JpaRepository<ChatSessionEntity, Long> {

    @Modifying
    @Query("UPDATE ChatSessionEntity c SET c.status = 'closed' WHERE c.userId = :userId AND c.status = 'active'")
    void closeOldSessions(@Param("userId") Long userId);

    @Query(value = "SELECT s.session_id as sessionId, u.full_name as name, u.email as email " +
            "FROM chat_sessions s JOIN users u ON s.user_id = u.user_id " +
            "WHERE s.cs_id = :csId AND s.status = 'active'", nativeQuery = true)
    List<Map<String, Object>> findActiveChatsForCS(@Param("csId") Long csId);
}