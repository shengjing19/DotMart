package com.echo.dotmart.dotmartCS.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.dotmartCS.entity.ChatMessageEntity;
import com.echo.dotmart.dotmartCS.repository.CSChatMessageRepository;
import com.echo.dotmart.dotmartCS.repository.CSChatSessionRepository;
import com.echo.dotmart.dotmartCS.service.CSChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dotmartCS/api/chat")
@CrossOrigin(origins = "*")
public class CSChatController {

    @Autowired private CSChatService chatService;
    @Autowired private CSChatSessionRepository sessionRepository;
    @Autowired private CSChatMessageRepository messageRepository;

    @PostMapping("/assign")
    public ApiResponse<Map<String, Object>> assign(@RequestBody Map<String, String> req) {
        String userEmail = req.get("userEmail");
        if (userEmail == null) return ApiResponse.error("用户信息缺失");

        Map<String, Object> res = chatService.assignCS(userEmail);
        if (res != null) {
            return ApiResponse.success("分配成功", res);
        }
        return ApiResponse.error("所有客服正忙，请稍后再试");
    }

    @PostMapping("/send")
    public ApiResponse<Boolean> send(@RequestBody ChatMessageEntity msg) {
        messageRepository.save(msg);
        return ApiResponse.success("发送成功", true);
    }

    @GetMapping("/poll")
    public ApiResponse<List<ChatMessageEntity>> poll(@RequestParam Long sessionId) {
        return ApiResponse.successList(messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId));
    }

    @GetMapping("/cs/list")
    public ApiResponse<List<Map<String, Object>>> getCsActiveList(@RequestParam Long csId) {
        return ApiResponse.successList(sessionRepository.findActiveChatsForCS(csId));
    }

    @PostMapping("/end")
    public ApiResponse<Boolean> endSession(@RequestBody Map<String, Long> req) {
        return ApiResponse.success("结束成功", chatService.endSession(req.get("sessionId")));
    }
}