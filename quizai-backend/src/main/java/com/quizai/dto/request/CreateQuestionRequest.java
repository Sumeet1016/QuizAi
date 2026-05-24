package com.quizai.dto.request;

import com.quizai.dto.request.CreateQuestionRequest.OptionRequest;
import com.quizai.entity.enums.Difficulty;
import com.quizai.entity.enums.QuestionType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CreateQuestionRequest {

    private Long chapterId;

    @NotBlank
    private String content;

    @NotNull
    private QuestionType questionType;

    @NotNull
    private Difficulty difficulty;

    private String explanation;

    @NotBlank
    private String topicTag;
    
    @NotEmpty
    private List<OptionRequest> options;



    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class OptionRequest {
        @NotBlank
        private String optionText;
        private Boolean isCorrect;
        private String optionLabel; // A/B/C/D

        
    }
}
