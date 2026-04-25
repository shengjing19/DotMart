package com.echo.dotmart.dotmartCS.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 客服人员实体
 */
@Data
@Entity
@Table(name = "customer_services")
public class CustomerServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cs_id")
    private Long csId;

    @Column(name = "work_id", unique = true, nullable = false)
    private String workId; // 工号

    private String name;
    private String email;
    private String password;

    // 状态: online, busy, offline
    private String status;

    @Column(name = "current_chat_user_id")
    private Long currentChatUserId;
}