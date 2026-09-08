package com.quizai.service;

import com.quizai.dto.response.*;
import com.quizai.entity.QuizAttempt;
import com.quizai.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    
    @Transactional(readOnly = true)
    public AdminAnalyticsResponse getAdminAnalytics() {
        // ... your existing admin code ...
        return null;
    }

    // ─── FOR ANALYTICS CONTROLLER ──────────────────────────────────────────
    
    @Transactional(readOnly = true)
    public AnalyticsResponse getDashboard(Long userId) {
        try {
            log.info("Fetching dashboard data for user: {}", userId);
            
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
            
            // ─── SUBJECT WISE PERFORMANCE ────────────────────────────────────
            Map<String, Double> subjectPerformance = getSubjectPerformance(userId);
            
            // ─── WEAK TOPICS ──────────────────────────────────────────────────
            List<String> weakTopics = getWeakTopics(userId);
            
            // ─── RECENT ATTEMPTS ──────────────────────────────────────────────
            List<RecentAttemptResponse> recentAttempts = new ArrayList<>();
            try {
                List<QuizAttempt> attempts = attemptRepository
                        .findTop5ByUserIdOrderBySubmittedAtDesc(userId);
                
                if (attempts != null && !attempts.isEmpty()) {
                    recentAttempts = attempts.stream()
                            .map(this::toRecentAttemptResponseSafe)  // ✅ Use safe method
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
                }
            } catch (Exception e) {
                log.error("Error fetching recent attempts: {}", e.getMessage(), e);
            }

            // ─── BUILD RESPONSE ──────────────────────────────────────────────
            return AnalyticsResponse.builder()
                    .averageScore(avgPercentage != null ? avgPercentage : 0.0)
                    .bestScore(bestPercentage != null ? bestPercentage : 0.0)
                    .totalTimeSpent(totalTime != null ? totalTime : 0L)
                    .totalAttempts(totalAttempts != null ? totalAttempts : 0L)
                    .correctAnswers(correctCount != null ? correctCount : 0L)
                    .wrongAnswers(wrongCount != null ? wrongCount : 0L)
                    .skippedAnswers(skippedCount != null ? skippedCount : 0L)
                    .bookmarkedQuestions(bookmarkedCount)
                    .streak(currentStreak)
                    .globalRank(rank)
                    .subjectPerformance(subjectPerformance)
                    .subjectWiseAvg(subjectPerformance)
                    .weakTopics(weakTopics)
                    .recentAttempts(recentAttempts)
                    .build();
                    
        } catch (Exception e) {
            log.error("Error in getDashboard for user {}: {}", userId, e.getMessage(), e);
            return getEmptyDashboardResponse();
        }
    }

    // ─── PRIVATE HELPER METHODS ──────────────────────────────────────────

    /**
     * ✅ SAFE method to convert attempt to response - handles null subject
     */
    private RecentAttemptResponse toRecentAttemptResponseSafe(QuizAttempt attempt) {
        try {
            if (attempt == null) {
                return null;
            }
            
            // Get quiz details safely
            String quizTitle = "Unknown Quiz";
            String subjectName = "General";
            Long quizId = null;
            
            try {
                if (attempt.getQuiz() != null) {
                    quizId = attempt.getQuiz().getId();
                    
                    // Get quiz title safely
                    try {
                        String title = attempt.getQuiz().getTitle();
                        quizTitle = (title != null && !title.isEmpty()) ? title : "Unknown Quiz";
                    } catch (Exception e) {
                        log.warn("Could not get quiz title for attempt {}: {}", attempt.getId(), e.getMessage());
                        quizTitle = "Unknown Quiz";
                    }
                    
                    // ✅ FIX: Check if subject is null before calling getName()
                    try {
                        if (attempt.getQuiz().getSubject() != null) {
                            String name = attempt.getQuiz().getSubject().getName();
                            subjectName = (name != null && !name.isEmpty()) ? name : "General";
                        } else {
                            // Subject is null, use default
                            subjectName = "General";
                            log.warn("Quiz {} has null subject for attempt {}", quizId, attempt.getId());
                        }
                    } catch (Exception e) {
                        log.warn("Could not get subject name for attempt {}: {}", attempt.getId(), e.getMessage());
                        subjectName = "General";
                    }
                }
            } catch (Exception e) {
                log.warn("Error accessing quiz data for attempt {}: {}", attempt.getId(), e.getMessage());
            }
            
            return RecentAttemptResponse.builder()
                    .attemptId(attempt.getId())
                    .quizId(quizId)
                    .quizTitle(quizTitle)
                    .subjectName(subjectName)
                    .score(attempt.getScore() != null ? attempt.getScore() : 0.0)
                    .percentage(attempt.getPercentage() != null ? attempt.getPercentage() : 0.0)
                    .status(attempt.getStatus())
                    .submittedAt(attempt.getSubmittedAt())
                    .startedAt(attempt.getStartedAt())
                    .build();
                    
        } catch (Exception e) {
            log.error("Error converting attempt {} to response: {}", 
                    attempt != null ? attempt.getId() : "null", e.getMessage());
            return null;
        }
    }

    private AnalyticsResponse getEmptyDashboardResponse() {
        return AnalyticsResponse.builder()
                .averageScore(0.0)
                .bestScore(0.0)
                .totalTimeSpent(0L)
                .totalAttempts(0L)
                .correctAnswers(0L)
                .wrongAnswers(0L)
                .skippedAnswers(0L)
                .bookmarkedQuestions(0L)
                .streak(0)
                .globalRank(0)
                .subjectPerformance(new HashMap<>())
                .subjectWiseAvg(new HashMap<>())
                .weakTopics(List.of("Complete a quiz to see insights"))
                .recentAttempts(new ArrayList<>())
                .build();
    }

    private int calculateStreak(Long userId) {
        try {
            List<LocalDateTime> submittedDates = attemptRepository.findSubmittedDatesByUserId(userId);
            if (submittedDates == null || submittedDates.isEmpty()) {
                return 0;
            }
            
            Set<LocalDateTime> uniqueDates = submittedDates.stream()
                    .map(date -> date.toLocalDate().atStartOfDay())
                    .collect(Collectors.toSet());
            
            List<LocalDateTime> sortedDates = new ArrayList<>(uniqueDates);
            sortedDates.sort(Collections.reverseOrder());
            
            int streak = 0;
            LocalDateTime currentDate = LocalDateTime.now().toLocalDate().atStartOfDay();
            
            for (LocalDateTime date : sortedDates) {
                long daysDiff = ChronoUnit.DAYS.between(date, currentDate);
                if (daysDiff == 0 && streak == 0) {
                    streak = 1;
                } else if (daysDiff == streak) {
                    streak++;
                } else if (daysDiff > streak) {
                    break;
                }
            }
            return streak;
        } catch (Exception e) {
            log.warn("Error calculating streak: {}", e.getMessage());
            return 0;
        }
    }

    private int calculateRank(Long userId) {
        try {
            List<Object[]> leaderboard = attemptRepository.findLeaderboardData(null);
            if (leaderboard == null || leaderboard.isEmpty()) {
                return 1;
            }
            
            int rank = 1;
            for (Object[] row : leaderboard) {
                Long userIdFromRow = (Long) row[0];
                if (userIdFromRow.equals(userId)) {
                    return rank;
                }
                rank++;
            }
            return leaderboard.size() + 1;
        } catch (Exception e) {
            log.warn("Error calculating rank: {}", e.getMessage());
            return 0;
        }
    }

    private Map<String, Double> getSubjectPerformance(Long userId) {
        try {
            List<Object[]> results = attemptRepository.findSubjectWiseAverageByUserId(userId);
            if (results == null || results.isEmpty()) {
                return new HashMap<>();
            }
            
            Map<String, Double> subjectMap = new HashMap<>();
            for (Object[] row : results) {
                if (row != null && row.length >= 2 && row[0] != null) {
                    String subjectName = (String) row[0];
                    Double avgScore = row[1] != null ? ((Number) row[1]).doubleValue() : 0.0;
                    subjectMap.put(subjectName, avgScore);
                }
            }
            return subjectMap;
        } catch (Exception e) {
            log.warn("Error getting subject performance: {}", e.getMessage());
            return new HashMap<>();
        }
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
            log.warn("Error getting weak topics: {}", e.getMessage());
            return List.of("Unable to calculate weak topics");
        }
    }
}