package com.quizai.dto.response;

import lombok.*;
import java.util.List;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardResponse {
    private Integer totalAttempts;
    private Double averageScore;
    private Double bestScore;
    private Long totalTimeSpentSeconds;
    private Integer rank;
    private Integer streak;               // consecutive days studied
    private Map<String, Double> subjectWiseAverage;
    private List<String> weakTopics;
    private List<RecentAttempt> recentAttempts;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RecentAttempt {
        private Long attemptId;
        private Long quizId;
        private String quizTitle;
        private String subjectName;
        private Double score;
        private Double percentage;
        private String status;
        private String totalTimeSpent;
    }
}
