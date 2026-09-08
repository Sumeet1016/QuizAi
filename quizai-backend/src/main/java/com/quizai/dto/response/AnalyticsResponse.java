package com.quizai.dto.response;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsResponse {
    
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

     private Integer streak;              
    private Integer globalRank; 
    
    // Performance breakdowns
    private List<String> weakTopics;
    private Map<String, Double> difficultyPerformance;
     private Map<String, Double> subjectWiseAvg; 
    private Map<String, Double> subjectPerformance;
     private List<RecentAttemptResponse> recentAttempts;
}