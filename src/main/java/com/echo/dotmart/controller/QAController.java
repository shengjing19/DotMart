package com.echo.dotmart.controller;

import com.echo.dotmart.common.ApiResponse;
import com.echo.dotmart.dto.QADTO;
import com.echo.dotmart.service.QAService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 商品问答控制器
 * 负责处理商品详情页面的问答互动逻辑，主要功能包括：
 * 1. 获取指定商品的问题及回答列表
 * 2. 处理用户的提问请求
 * 3. 处理用户的回答请求
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class QAController {

    @Autowired private QAService qaService;

    // 获取问题
    @GetMapping("/questions")
    public ApiResponse<List<QADTO.QuestionDTO>> getQuestions(@RequestParam Long productId) {
        return ApiResponse.successList(qaService.getQuestions(productId));
    }

    // 提问
    @PostMapping("/questions")
    public ApiResponse<Boolean> addQuestion(@RequestBody QADTO.QuestionRequest req) {
        boolean success = qaService.addQuestion(req);
        return success ? ApiResponse.success(true) : ApiResponse.error("提问失败");
    }

    // 回答
    @PostMapping("/answers")
    public ApiResponse<Boolean> addAnswer(@RequestBody QADTO.AnswerRequest req) {
        boolean success = qaService.addAnswer(req);
        return success ? ApiResponse.success(true) : ApiResponse.error("回答失败");
    }
}