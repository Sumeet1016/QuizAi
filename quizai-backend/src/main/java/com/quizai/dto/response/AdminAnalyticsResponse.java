package com.quizai.dto.response;

import java.util.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminAnalyticsResponse {
    private long totalUsers;
    private long activeUsersToday;
    private long totalAttempts;
    private long totalQuestions;
    private long totalQuizzes;
    private double platformAvgScore;
    private Map<String, Long> attemptsBySubject;
    private Map<String, Long> userRegistrationsByDate; // last 7 days
}
