package com.echo.dotmart.dotmartCS.repository;

import com.echo.dotmart.dotmartCS.entity.ChatMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CSChatMessageRepository extends JpaRepository<ChatMessageEntity, Long> {
    List<ChatMessageEntity> findBySessionIdOrderByCreatedAtAsc(Long sessionId);
}