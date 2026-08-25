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
public class QuestionResponse {
    
    private Long id;
    private String content;
    private QuestionType questionType;
    private Difficulty difficulty;
    private String explanation;
    private Boolean isBookmarked;
    private Boolean isAiGenerated;
    private Boolean isVerified;
    private String topicTag;          // ⭐ ADD THIS
    private Long chapterId;           // ⭐ ADD THIS
    private String chapterName;
    private Long subjectId;
    private String subjectName;
    private LocalDateTime createdAt;
    private List<OptionResponse> options;
    
    // ⭐ INNER CLASS
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OptionResponse {
        private Long id;
        private String optionText;
        private String optionLabel;
        private Boolean isCorrect;
    }
}