package com.quizai.service;

import com.quizai.dto.response.*;
import com.quizai.entity.*;
import com.quizai.entity.enums.AttemptStatus;
import com.quizai.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final QuizAttemptRepository attemptRepository;
    private final UserAnswerRepository answerRepository;
    private final BookmarkRepository bookmarkRepository;
    private final UserRepository userRepository;
    private final QuizRepository quizRepository;

    // ─── FOR ADMIN CONTROLLER ──────────────────────────────────────────────
    
    /**
     * Get platform-wide analytics for admin dashboard
     */
    public AdminAnalyticsResponse getAdminAnalytics() {
        // Total users
        long totalUsers = userRepository.count();
        
        // Total quizzes
        long totalQuizzes = quizRepository.count();
        
        // Total attempts
        long totalAttempts = attemptRepository.count();
        
        // Completed attempts
        long completedAttempts = attemptRepository.countCompletedAttempts();
        
        // Average score across all attempts
        Double averageScore = attemptRepository.findAveragePercentageByUserId(null);
        
        // Active users (users who attempted in last 7 days)
        LocalDateTime weekAgo = LocalDateTime.now().minus(7, ChronoUnit.DAYS);
        long activeUsers = attemptRepository.countDistinctUsersBySubmittedAtAfter(weekAgo);
        
        // Quizzes created in last 30 days
        LocalDateTime monthAgo = LocalDateTime.now().minus(30, ChronoUnit.DAYS);
        long newQuizzes = quizRepository.countByCreatedAtAfter(monthAgo);
        
        // Most popular quizzes
        List<Object[]> popularQuizzes = attemptRepository.findMostPopularQuizzes();
        List<AdminAnalyticsResponse.QuizStats> topQuizzes = popularQuizzes.stream()
                .limit(5)
                .map(row -> AdminAnalyticsResponse.QuizStats.builder()
                        .quizId((Long) row[0])
                        .quizTitle((String) row[1])
                        .attemptCount((Long) row[2])
                        .build())
                .collect(Collectors.toList());
        
        // Daily attempts (last 7 days)
        List<AdminAnalyticsResponse.DailyStats> dailyStats = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDateTime day = LocalDateTime.now().minus(i, ChronoUnit.DAYS);
            LocalDateTime nextDay = day.plus(1, ChronoUnit.DAYS);
            long count = attemptRepository.countBySubmittedAtBetween(day, nextDay);
            dailyStats.add(AdminAnalyticsResponse.DailyStats.builder()
                    .date(day.toLocalDate().toString())
                    .attempts(count)
                    .build());
        }
        
        return AdminAnalyticsResponse.builder()
                .totalUsers(totalUsers)
                .totalQuizzes(totalQuizzes)
                .totalAttempts(totalAttempts)
                .completedAttempts(completedAttempts)
                .averageScore(averageScore != null ? averageScore : 0.0)
                .activeUsers(activeUsers)
                .newQuizzes(newQuizzes)
                .topQuizzes(topQuizzes)
                .dailyStats(dailyStats)
                .build();
    }

    // ─── FOR ANALYTICS CONTROLLER ──────────────────────────────────────────
    
    /**
     * Get student dashboard stats
     */
    public DashboardResponse getDashboard(Long userId) {
        // ─── BASIC STATS ─────────────────────────────────────────────────
        Double avgPercentage = attemptRepository.findAveragePercentageByUserId(userId);
        Double bestPercentage = attemptRepository.findBestPercentageByUserId(userId);
        Long totalTime = attemptRepository.findTotalTimeByUserId(userId);
        Long totalAttempts = attemptRepository.countCompletedAttempts();
        
        // ─── ANSWER STATS ────────────────────────────────────────────────
        Long correctCount = answerRepository.countCorrectAnswersByUserId(userId);
        Long wrongCount = answerRepository.countWrongAnswersByUserId(userId);
        Long skippedCount = answerRepository.countSkippedAnswersByUserId(userId);
        
        // ─── BOOKMARK STATS ──────────────────────────────────────────────
        long bookmarkedCount = bookmarkRepository.countByUserId(userId);
        
        // ─── CURRENT STREAK ──────────────────────────────────────────────
        int currentStreak = calculateStreak(userId);
        
        // ─── RANK ──────────────────────────────────────────────────────────
        int rank = calculateRank(userId);
        
        // ─── CHAPTER PERFORMANCE (WEAK TOPICS) ──────────────────────────
        List<String> weakTopics = getWeakTopics(userId);
        
        // ─── RECENT ATTEMPTS ──────────────────────────────────────────────
        List<RecentAttemptResponse> recentAttempts = attemptRepository
                .findTop5ByUserIdOrderBySubmittedAtDesc(userId)
                .stream()
                .map(this::toRecentAttemptResponse)
                .collect(Collectors.toList());

        return DashboardResponse.builder()
                .averageScore(avgPercentage != null ? avgPercentage : 0.0)
                .bestScore(bestPercentage != null ? bestPercentage : 0.0)
                .totalTimeSpent(totalTime != null ? totalTime : 0L)
                .totalAttempts(totalAttempts)
                .correctAnswers(correctCount != null ? correctCount : 0L)
                .wrongAnswers(wrongCount != null ? wrongCount : 0L)
                .skippedAnswers(skippedCount != null ? skippedCount : 0L)
                .bookmarkedQuestions(bookmarkedCount)
                .currentStreak(currentStreak)
                .rank(rank)
                .weakTopics(weakTopics)
                .recentAttempts(recentAttempts)
                .build();
    }

    // ─── PRIVATE HELPER METHODS ──────────────────────────────────────────

    private int calculateStreak(Long userId) {
        List<LocalDateTime> submittedDates = attemptRepository
                .findSubmittedDatesByUserId(userId);
        
        if (submittedDates == null || submittedDates.isEmpty()) {
            return 0;
        }
        
        int streak = 0;
        LocalDateTime currentDate = LocalDateTime.now().toLocalDate().atStartOfDay();
        
        for (LocalDateTime date : submittedDates) {
            LocalDateTime attemptDate = date.toLocalDate().atStartOfDay();
            long daysDiff = ChronoUnit.DAYS.between(attemptDate, currentDate);
            
            if (daysDiff == streak) {
                streak++;
            } else if (daysDiff > streak) {
                break;
            }
        }
        
        return streak;
    }

    private int calculateRank(Long userId) {
        // Get all users ranked by average score
        List<Object[]> leaderboard = attemptRepository.findLeaderboardData(null);
        
        int rank = 1;
        for (Object[] row : leaderboard) {
            Long userIdFromRow = (Long) row[0];
            if (userIdFromRow.equals(userId)) {
                return rank;
            }
            rank++;
        }
        return rank;
    }

    private List<String> getWeakTopics(Long userId) {
        try {
            List<Object[]> results = answerRepository.findChapterPerformanceByUserId(userId);
            
            if (results == null || results.isEmpty()) {
                return List.of("No data available");
            }

            return results.stream()
                    .filter(row -> row != null && row.length >= 3)
                    .filter(row -> row[0] != null)
                    .sorted(Comparator.comparingDouble(row -> {
                        try {
                            Number correct = (Number) row[1];
                            Number total = (Number) row[2];
                            if (total == null || total.doubleValue() == 0.0) {
                                return Double.MAX_VALUE;
                            }
                            return correct.doubleValue() / total.doubleValue();
                        } catch (Exception e) {
                            return Double.MAX_VALUE;
                        }
                    }))
                    .limit(5)
                    .map(row -> {
                        try {
                            return (String) row[0];
                        } catch (Exception e) {
                            return "Unknown";
                        }
                    })
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting weak topics for user {}: {}", userId, e.getMessage());
            return List.of("Unable to calculate weak topics");
        }
    }

    private RecentAttemptResponse toRecentAttemptResponse(QuizAttempt attempt) {
        return RecentAttemptResponse.builder()
                .attemptId(attempt.getId())
                .quizId(attempt.getQuiz().getId())
                .quizTitle(attempt.getQuiz().getTitle())
                .score(attempt.getScore())
                .percentage(attempt.getPercentage())
                .status(attempt.getStatus())
                .submittedAt(attempt.getSubmittedAt())
                .startedAt(attempt.getStartedAt())
                .build();
    }
}