package com.quizai.dto.response;

import com.quizai.entity.enums.AttemptStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecentAttemptResponse {
    
    private Long attemptId;
    private Long quizId;           // ⭐ Changed from quizId to match builder
    private String quizTitle;
    private String subjectName;
    private Double score;
    private Double percentage;
    private AttemptStatus status;
    private LocalDateTime submittedAt;
    private LocalDateTime startedAt;
}