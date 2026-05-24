package com.quizai.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizAttemptStartResponse {

    private Long attemptId;
    private Long quizId;
    private String quizTitle;
    private Integer durationMinutes;
    private Integer totalQuestions;
    private Double marksPerQuestion;
    private Double negativeMarking;
    private List<QuizQuestionResponse> questions;
    private LocalDateTime startedAt;
}