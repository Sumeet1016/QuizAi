package com.quizai.dto.response;

import com.quizai.entity.enums.Difficulty;
import com.quizai.entity.enums.QuestionType;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizAttemptStartResponse {
    
    private Long attemptId;
    private Long quizId;
    private String quizTitle;
    private Integer totalQuestions;
    private Integer durationMinutes;
    private List<QuestionDTO> questions;
    private LocalDateTime startedAt;
    
    // ⭐ INNER CLASS - Question DTO
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class QuestionDTO {
        private Long id;
        private String content;
        private QuestionType questionType;
        private Difficulty difficulty;
        private List<OptionDTO> options;
    }
    
    // ⭐ INNER CLASS - Option DTO
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OptionDTO {
        private Long id;
        private String optionText;
        private String optionLabel;
    }
}