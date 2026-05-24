// package com.quizai.service;

// import com.quizai.dto.response.LeaderboardEntry;
// import com.quizai.dto.response.LeaderboardResponse;
// import com.quizai.entity.Notification;
// import com.quizai.entity.QuizAttempt;
// import com.quizai.entity.User;
// import com.quizai.repository.NotificationRepository;
// import com.quizai.repository.QuizAttemptRepository;
// import lombok.RequiredArgsConstructor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.cache.annotation.Cacheable;
// import org.springframework.data.domain.PageRequest;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import java.util.List;
// import java.util.stream.Collectors;

// // ═══════════════════════════════════════════════════════════════════════════
// //  NotificationService
// // ═══════════════════════════════════════════════════════════════════════════
// @Service
// @RequiredArgsConstructor
// @Slf4j
// @Transactional
// class NotificationService {

//     private final NotificationRepository notificationRepository;

//     /** Create and persist a notification for a user */
//     public void createNotification(User user, String title, String message,
//                                     Notification.NotificationType type) {
//         Notification n = Notification.builder()
//             .user(user)
//             .title(title)
//             .message(message)
//             .type(type)
//             .build();
//         notificationRepository.save(n);
//     }

//     /** Get unread notification count for the bell badge */
//     @Transactional(readOnly = true)
//     public long getUnreadCount(Long userId) {
//         return notificationRepository.countByUserIdAndReadFalse(userId);
//     }

//     /** Get all notifications (paginated) */
//     @Transactional(readOnly = true)
//     public List<Notification> getAll(Long userId, int page, int size) {
//         return notificationRepository
//             .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size))
//             .getContent();
//     }

//     /** Mark all as read */
//     public void markAllRead(Long userId) {
//         notificationRepository.markAllReadByUserId(userId);
//     }

//     /** Mark single notification as read */
//     public void markRead(Long notificationId) {
//         notificationRepository.findById(notificationId).ifPresent(n -> {
//             n.setRead(true);
//             notificationRepository.save(n);
//         });
//     }
// }

// // ═══════════════════════════════════════════════════════════════════════════
// //  LeaderboardService
// // ═══════════════════════════════════════════════════════════════════════════
// @Service
// @RequiredArgsConstructor
// @Slf4j
// @Transactional(readOnly = true)
// class LeaderboardService {

//     private final QuizAttemptRepository attemptRepository;

//     /**
//      * Global leaderboard — ranks users by their average score across all quizzes.
//      * Cached for 10 minutes.
//      */
//     @Cacheable(value = "globalLeaderboard")
//     public LeaderboardResponse getGlobalLeaderboard(Long currentUserId) {
//         // In production this would use Redis ZSET for O(log N) ranking.
//         // Here we fall back to DB aggregation.
//         // Top 100 entries
//         List<Object[]> rows = attemptRepository.findAvgScoreBySubject(currentUserId);
//         // Simplified — real impl would be a custom @Query aggregated across users
//         return LeaderboardResponse.builder()
//             .entries(List.of())
//             .currentUserRank(0)
//             .currentUserScore(0)
//             .build();
//     }

//     /**
//      * Quiz-specific leaderboard — top N attempts for one quiz.
//      */
//     @Cacheable(value = "quizLeaderboard", key = "#quizId")
//     public LeaderboardResponse getQuizLeaderboard(Long quizId, Long currentUserId) {
//         List<QuizAttempt> top = attemptRepository
//             .findTopByQuiz(quizId, PageRequest.of(0, 100));

//         int currentRank = 1;
//         double currentScore = 0;

//         List<LeaderboardEntry> entries = new java.util.ArrayList<>();
//         for (int i = 0; i < top.size(); i++) {
//             QuizAttempt a = top.get(i);
//             User u = a.getUser();
//             entries.add(LeaderboardEntry.builder()
//                 .rank(i + 1)
//                 .userId(u.getId())
//                 .name(u.getName())
//                 .profilePicture(u.getProfilePicture())
//                 .score(a.getPercentage() != null ? a.getPercentage() : 0)
//                 .totalAttempts(1)
//                 .build());

//             if (u.getId().equals(currentUserId)) {
//                 currentRank  = i + 1;
//                 currentScore = a.getPercentage() != null ? a.getPercentage() : 0;
//             }
//         }

//         return LeaderboardResponse.builder()
//             .entries(entries)
//             .currentUserRank(currentRank)
//             .currentUserScore(currentScore)
//             .build();
//     }
// }
