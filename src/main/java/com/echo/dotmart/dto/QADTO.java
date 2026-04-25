package com.echo.dotmart.dto;

import com.echo.dotmart.entity.Answer;
import com.echo.dotmart.entity.Question;
import lombok.Data;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 问答模块传输对象集合 (Container)
 * 包含问答模块所有的输入(Request)与输出(DTO)对象：
 * 1. QuestionDTO/AnswerDTO: 用于返回展示数据
 * 2. QuestionRequest/AnswerRequest: 用于接收提交数据
 * by shengjing19(Hisx12123)
 * 2026/2/17
 */
public class QADTO {

    @Data
    public static class QuestionDTO {
        private Long questionId;
        private Long productId;
        private String userName;
        private String content;
        private String createdAt;
        private List<AnswerDTO> answers;

        public static QuestionDTO fromEntity(Question q) {
            QuestionDTO dto = new QuestionDTO();
            dto.setQuestionId(q.getQuestionId());
            dto.setProductId(q.getProductId());
            dto.setUserName(q.getUser().getFullName());
            dto.setContent(q.getContent());
            dto.setCreatedAt(q.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            dto.setAnswers(q.getAnswers().stream().map(AnswerDTO::fromEntity).collect(Collectors.toList()));
            return dto;
        }
    }

    @Data
    public static class AnswerDTO {
        private Long answerId;
        private String userName;
        private String content;
        private Boolean isBrandExpert;
        private Integer helpfulCount;
        private String createdAt;

        public static AnswerDTO fromEntity(Answer a) {
            AnswerDTO dto = new AnswerDTO();
            dto.setAnswerId(a.getAnswerId());
            dto.setUserName(a.getUser().getFullName());
            dto.setContent(a.getContent());
            dto.setIsBrandExpert(a.getIsBrandExpert());
            dto.setHelpfulCount(a.getHelpfulCount());
            dto.setCreatedAt(a.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            return dto;
        }
    }

    @Data
    public static class QuestionRequest {
        private Long productId;
        private String userEmail;
        private String content;
    }

    @Data
    public static class AnswerRequest {
        private Long questionId;
        private String userEmail;
        private String content;
    }
}