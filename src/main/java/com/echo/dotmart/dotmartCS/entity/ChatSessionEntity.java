package com.echo.dotmart.dotmartCS.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 会话表
 */
@Data
@Entity
@Table(name = "chat_sessions")
public class ChatSessionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "cs_id")
    private Long csId;

    private String status; // active, closed

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}