package com.quizai.service;

import com.quizai.dto.response.AdminAnalyticsResponse;
import com.quizai.dto.response.DashboardResponse;
import com.quizai.entity.QuizAttempt;
import com.quizai.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AnalyticsService {

    private final QuizAttemptRepository attemptRepository;
    private final UserAnswerRepository answerRepository;
    private final UserRepository userRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;

    // ── STUDENT DASHBOARD ────────────────────────────────────────────────
    @Cacheable(value = "dashboard", key = "#userId")
    public DashboardResponse getDashboard(Long userId) {

        List<QuizAttempt> allAttempts = attemptRepository.findByUser_IdOrderByStartedAtDesc(userId);
        List<QuizAttempt> completedAttempts = allAttempts.stream()
                .filter(a -> a.getStatus() == com.quizai.entity.enums.AttemptStatus.COMPLETED)
                .collect(Collectors.toList());

        int totalAttempts = completedAttempts.size();

        double avgScore = completedAttempts.stream()
                .mapToDouble(a -> a.getPercentage() != null ? a.getPercentage() : 0.0)
                .average()
                .orElse(0.0);

        double bestScore = completedAttempts.stream()
                .mapToDouble(a -> a.getPercentage() != null ? a.getPercentage() : 0.0)
                .max()
                .orElse(0.0);

        Long totalSeconds = attemptRepository.findTotalTimeByUserId(userId);
        long totalTimeSpentSeconds = totalSeconds != null ? totalSeconds : 0L;

        // Subject-wise average
        Map<String, Double> subjectWise = new LinkedHashMap<>();
        completedAttempts.stream()
                .filter(a -> a.getQuiz() != null)
                .collect(Collectors.groupingBy(
                        a -> a.getQuiz().getSubject() != null
                                ? a.getQuiz().getSubject().getName()
                                : "General",
                        LinkedHashMap::new,
                        Collectors.averagingDouble(a -> a.getPercentage() != null ? a.getPercentage() : 0.0)))
                .forEach((subject, average) ->
                        subjectWise.put(subject, Math.round(average * 10.0) / 10.0));

        // Weak topics fallback: use weak-performing chapters from answered questions
        List<String> weakTopics = answerRepository.findChapterPerformanceByUserId(userId).stream()
                .filter(row -> row[0] != null)
                .sorted(Comparator.comparingDouble(row -> {
                    Number correct = (Number) row[1];
                    Number total = (Number) row[2];
                    if (total == null || total.doubleValue() == 0.0) {
                        return Double.MAX_VALUE;
                    }
                    return correct.doubleValue() / total.doubleValue();
                }))
                .limit(5)
                .map(row -> (String) row[0])
                .collect(Collectors.toList());

        // Recent attempts
        List<DashboardResponse.RecentAttempt> recent = attemptRepository
                .findByUser_IdOrderByStartedAtDesc(userId, PageRequest.of(0, 5))
                .getContent()
                .stream()
                .map(a -> DashboardResponse.RecentAttempt.builder()
                        .attemptId(a.getId())
                        .quizId(a.getQuiz() != null ? a.getQuiz().getId() : null)
                        .quizTitle(a.getQuiz() != null ? a.getQuiz().getTitle() : "Unknown Quiz")
                        .subjectName(
                                a.getQuiz() != null && a.getQuiz().getSubject() != null
                                        ? a.getQuiz().getSubject().getName()
                                        : "General")
                        .score(a.getScore() != null ? a.getScore() : 0)
                        .percentage(a.getPercentage() != null ? a.getPercentage() : 0)
                        .status(a.getStatus().name())
                        .totalTimeSpent(formatSeconds(a.getTimeTakenSeconds() != null ? a.getTimeTakenSeconds() : 0))
                        .build())
                .collect(Collectors.toList());

        int streak = calculateStreak(userId);

        return DashboardResponse.builder()
                .totalAttempts(totalAttempts)
                .averageScore(Math.round(avgScore * 10.0) / 10.0)
                .bestScore(Math.round(bestScore * 10.0) / 10.0)
                .totalTimeSpentSeconds(totalTimeSpentSeconds)
                .rank(1) // TODO: Redis leaderboard
                .streak(streak)
                .subjectWiseAverage(subjectWise)
                .weakTopics(weakTopics)
                .recentAttempts(recent)
                .build();
    }

    // ── ADMIN ANALYTICS ──────────────────────────────────────────────────
    @Cacheable(value = "adminAnalytics")
    public AdminAnalyticsResponse getAdminAnalytics() {

        long totalUsers = userRepository.count();
        long totalAttempts = attemptRepository.count();
        long totalQuestions = questionRepository.count();
        long totalQuizzes = quizRepository.count();
        List<QuizAttempt> allAttempts = attemptRepository.findAll();
        List<com.quizai.entity.User> allUsers = userRepository.findAll();

        // Correct active users (last 24h based on attempts)
        LocalDateTime since = LocalDateTime.now().minusDays(1);
        long activeToday = allAttempts.stream()
                .filter(a -> a.getStartedAt() != null && !a.getStartedAt().isBefore(since))
                .map(a -> a.getUser().getId())
                .filter(Objects::nonNull)
                .distinct()
                .count();

        // User registrations last 7 days (FIXED)
        Map<String, Long> registrationsByDate = new LinkedHashMap<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);

            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = start.plusDays(1);

            String label = date.toString();

            registrationsByDate.put(label,
                    allUsers.stream()
                            .filter(u -> u.getCreatedAt() != null)
                            .filter(u -> !u.getCreatedAt().isBefore(start) && u.getCreatedAt().isBefore(end))
                            .count());
        }

        double platformAvgScore = allAttempts.stream()
                .filter(a -> a.getStatus() == com.quizai.entity.enums.AttemptStatus.COMPLETED)
                .mapToDouble(a -> a.getPercentage() != null ? a.getPercentage() : 0.0)
                .average()
                .orElse(0.0);

        Map<String, Long> attemptsBySubject = allAttempts.stream()
                .filter(a -> a.getQuiz() != null)
                .collect(Collectors.groupingBy(
                        a -> a.getQuiz().getSubject() != null
                                ? a.getQuiz().getSubject().getName()
                                : "General",
                        Collectors.counting()));

        return AdminAnalyticsResponse.builder()
                .totalUsers(totalUsers)
                .activeUsersToday(activeToday)
                .totalAttempts(totalAttempts)
                .totalQuestions(totalQuestions)
                .totalQuizzes(totalQuizzes)
                .platformAvgScore(Math.round(platformAvgScore * 10.0) / 10.0)
                .attemptsBySubject(attemptsBySubject)
                .userRegistrationsByDate(registrationsByDate)
                .build();
    }

    // ── STREAK LOGIC ─────────────────────────────────────────────────────
    private int calculateStreak(Long userId) {

        List<QuizAttempt> attempts = attemptRepository.findByUser_IdOrderByStartedAtDesc(userId);

        if (attempts.isEmpty())
            return 0;

        Set<LocalDate> activeDates = attempts.stream()
                .map(a -> a.getSubmittedAt() != null
                        ? a.getSubmittedAt().toLocalDate()
                        : null)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        int streak = 0;
        LocalDate today = LocalDate.now();

        // If no attempt today → start from yesterday
        if (!activeDates.contains(today)) {
            today = today.minusDays(1);
        }

        while (activeDates.contains(today)) {
            streak++;
            today = today.minusDays(1);
        }

        return streak;
    }

    // ── FORMAT TIME ──────────────────────────────────────────────────────
    private String formatSeconds(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;

        if (hours > 0)
            return hours + "h " + minutes + "m";
        return minutes + "m";
    }
}
