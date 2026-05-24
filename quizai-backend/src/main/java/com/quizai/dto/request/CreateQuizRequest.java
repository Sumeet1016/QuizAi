package com.quizai.dto.request;

import com.quizai.entity.enums.QuizType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CreateQuizRequest {

    @NotBlank
    private String title;

    @NotNull
    private QuizType quizType;

    private Long subjectId;
    private Long chapterId;

    @Min(1) @Max(360)
    @Builder.Default
    private Integer durationMinutes = 60;

    @Builder.Default
    private Double negativeMarking = 1.0;

    @NotEmpty(message = "At least one question is required")
    private List<Long> questionIds;

    @Builder.Default
    private Boolean isPublished = false;
}
