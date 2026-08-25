package com.quizai.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminAnalyticsResponse {
    
    private Long totalUsers;
    private Long totalQuizzes;
    private Long totalAttempts;
    private Long completedAttempts;
    private Double averageScore;
    private Long activeUsers;
    private Long newQuizzes;
    private List<QuizStats> topQuizzes;
    private List<DailyStats> dailyStats;
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class QuizStats {
        private Long quizId;
        private String quizTitle;
        private Long attemptCount;
    }
    
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DailyStats {
        private String date;
        private Long attempts;
    }
}