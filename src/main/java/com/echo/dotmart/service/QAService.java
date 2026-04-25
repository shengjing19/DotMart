package com.echo.dotmart.service;

import com.echo.dotmart.dto.QADTO;
import com.echo.dotmart.entity.*;
import com.echo.dotmart.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 问答模块业务服务 (QA Service)
 * 将 Question 实体与其下的 Answer 列表组装成 DTO 返回给前端。
 * 校验用户状态并保存新问题。
 * 支持用户或专家对问题进行回复。
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
@Service
public class QAService {
    @Autowired private QuestionRepository questionRepository;
    @Autowired private AnswerRepository answerRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ProductRepository productRepository; // 需确保有这个Repo

    public List<QADTO.QuestionDTO> getQuestions(Long productId) {
        return questionRepository.findByProductIdOrderByCreatedAtDesc(productId)
                .stream().map(QADTO.QuestionDTO::fromEntity).collect(Collectors.toList());
    }

    @Transactional
    public boolean addQuestion(QADTO.QuestionRequest req) {
        User user = userRepository.findByEmail(req.getUserEmail()).orElse(null);
        if (user == null) return false;

        Question q = new Question();
        q.setProductId(req.getProductId());
        q.setUser(user);
        q.setContent(req.getContent());
        questionRepository.save(q);
        return true;
    }

    @Transactional
    public boolean addAnswer(QADTO.AnswerRequest req) {
        User user = userRepository.findByEmail(req.getUserEmail()).orElse(null);
        Question question = questionRepository.findById(req.getQuestionId()).orElse(null);
        if (user == null || question == null) return false;

        Answer a = new Answer();
        a.setQuestion(question);
        a.setUser(user);
        a.setContent(req.getContent());
        a.setIsBrandExpert(false);
        answerRepository.save(a);
        return true;
    }
}