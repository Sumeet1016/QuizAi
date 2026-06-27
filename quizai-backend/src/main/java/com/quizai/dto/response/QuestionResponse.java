package com.quizai.dto.response;

import com.quizai.entity.enums.Difficulty;
import com.quizai.entity.enums.QuestionType;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QuestionResponse {
    private Long id;
    private Long chapterId;
    private String chapterName;
    private String content;
    private String topicTag; 
    private String subjectName;
    private QuestionType questionType;
    private Difficulty difficulty;
    private String explanation;
    private Boolean isAiGenerated;
    private Boolean isVerified;
    private List<OptionResponse> options;
    private LocalDateTime createdAt;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OptionResponse {
        private Long id;
        private String optionText;
        private String optionLabel;
        private Boolean isCorrect;
    }
}
