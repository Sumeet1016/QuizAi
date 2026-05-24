package com.quizai.dto.request;

import com.quizai.entity.enums.Difficulty;
import com.quizai.entity.enums.QuestionType;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AIGenerateRequest {

    @NotBlank(message = "Study material is required")
    @Size(min = 50, message = "Please paste at least 50 characters of content")
    private String content;

    @Min(value = 1) @Max(value = 50)
    @Builder.Default
    private Integer numberOfQuestions = 10;

    @NotNull
    @Builder.Default
    private Difficulty difficulty = Difficulty.MEDIUM;

    @NotNull
    @Builder.Default
    private QuestionType questionType = QuestionType.MCQ;

    /** If true, generated questions are saved and a quiz is created */
    @Builder.Default
    private Boolean saveAsQuiz = false;

    private String quizTitle;
    private Long chapterId;
}
