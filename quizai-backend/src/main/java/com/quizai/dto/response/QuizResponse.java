package com.quizai.dto.response;

import com.quizai.entity.enums.QuizType;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QuizResponse {
    private Long id;
    private String title;
    private QuizType quizType;
    private Long subjectId;
    private String subjectName;
    private Long chapterId;
    private String chapterName;
    private Integer durationMinutes;
    private Integer totalQuestions;
    private Integer totalMarks;
    private Double negativeMarking;
    private Boolean isPublished;
    private LocalDateTime createdAt;
    private List<QuestionResponse> questions; // populated only when starting attempt
}
