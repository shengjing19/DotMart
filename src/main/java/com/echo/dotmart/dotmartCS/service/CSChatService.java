package com.echo.dotmart.dotmartCS.service;

import com.echo.dotmart.dotmartCS.entity.ChatMessageEntity;
import com.echo.dotmart.dotmartCS.entity.ChatSessionEntity;
import com.echo.dotmart.dotmartCS.entity.CustomerServiceEntity;
import com.echo.dotmart.dotmartCS.repository.CSChatMessageRepository;
import com.echo.dotmart.dotmartCS.repository.CSChatSessionRepository;
import com.echo.dotmart.dotmartCS.repository.CSRepository;
import com.echo.dotmart.entity.User;
import com.echo.dotmart.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class CSChatService {

    @Autowired private CSRepository csRepository;
    @Autowired private CSChatSessionRepository sessionRepository;
    @Autowired private CSChatMessageRepository messageRepository;
    @Autowired private UserRepository userRepository; // 跨模块调用获取用户ID

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> assignCS(String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElse(null);
        if (user == null) return null;

        CustomerServiceEntity cs = csRepository.findRandomOnlineCS();
        if (cs == null) return null;

        // 关闭该用户之前的活跃会话
        sessionRepository.closeOldSessions(user.getUserId());

        // 创建新会话
        ChatSessionEntity session = new ChatSessionEntity();
        session.setUserId(user.getUserId());
        session.setCsId(cs.getCsId());
        session.setStatus("active");
        session = sessionRepository.save(session);

        // 将客服状态设为 busy
        csRepository.updateStatus(cs.getCsId(), "busy");

        Map<String, Object> result = new HashMap<>();
        result.put("csName", cs.getName());
        result.put("sessionId", session.getSessionId());
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean endSession(Long sessionId) {
        ChatSessionEntity session = sessionRepository.findById(sessionId).orElse(null);
        if (session != null) {
            session.setStatus("closed");
            sessionRepository.save(session);

            // 释放客服
            csRepository.updateStatus(session.getCsId(), "online");

            // 插入系统消息
            ChatMessageEntity sysMsg = new ChatMessageEntity();
            sysMsg.setSessionId(sessionId);
            sysMsg.setSenderType("user");
            sysMsg.setContent("[系统] 用户已结束对话");
            messageRepository.save(sysMsg);
            return true;
        }
        return false;
    }
}