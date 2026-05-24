package com.quizai.dto.request;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SubmitAttemptRequest {

    private Long attemptId;

    private List<AnswerItem> answers;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class AnswerItem {
        private Long questionId;
        private Long selectedOptionId; // null = skipped
        private Integer timeSpentSeconds;
    }

}
