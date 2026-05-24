package com.quizai.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecentAttemptResponse {

    private Long attemptId;

    private String quizTitle;

    private String subjectName;

    private Double score;

    private Double percentage;

    private String status;

    private LocalDateTime submittedAt;
}