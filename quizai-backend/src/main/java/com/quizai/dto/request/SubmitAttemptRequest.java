package com.quizai.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmitAttemptRequest {
    
    private Long attemptId; // From URL path
    
    @Valid
    @NotNull(message = "Answers cannot be null")
    private List<AnswerRequest> answers;
    
    // ⭐ INNER CLASS - Add this
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AnswerRequest {
        @NotNull(message = "Question ID is required")
        private Long questionId;
        
        private Long selectedOptionId; // Can be null for skipped
    }
}