package com.quizai.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse {
    
    // Basic stats
    private Double averageScore;
    private Double bestScore;
    private Long totalTimeSpent;
    private Long totalAttempts;
    
    // Answer stats
    private Long correctAnswers;
    private Long wrongAnswers;
    private Long skippedAnswers;
    
    // Bookmark stats
    private Long bookmarkedQuestions;
    
    // Engagement stats
    private Integer currentStreak;
    private Integer rank;
    
    // Performance breakdowns
    private List<String> weakTopics;
    private List<RecentAttemptResponse> recentAttempts;
}