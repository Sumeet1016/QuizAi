package com.quizai.dto.response;

import com.quizai.entity.enums.AttemptStatus;
import com.quizai.entity.enums.Difficulty;
import com.quizai.entity.enums.QuestionType;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AttemptResultResponse {
    private Long attemptId;
    private Long quizId;
    private String quizTitle;
    private Double score;
    private Integer correctCount;
    private Integer wrongCount;
    private Integer skippedCount;
    private Double percentage;
    private Integer timeTakenSeconds;
    private Integer rankAtTime;
    private AttemptStatus status;
    private LocalDateTime submittedAt;
    private List<AnswerReview> answerReviews;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AnswerReview {
        private Long questionId;
        private String questionContent;
        private QuestionType questionType;
        private Difficulty difficulty;
        private String explanation;
        private Long selectedOptionId;
        private Long correctOptionId;
        private Boolean isCorrect;
        private Boolean isSkipped;
        private Boolean isBookmarked;
        private List<QuestionResponse.OptionResponse> options;
    }
}
