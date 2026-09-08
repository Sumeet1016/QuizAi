package com.quizai.service;

import com.quizai.dto.response.LeaderboardResponse;
import com.quizai.entity.QuizAttempt;
import com.quizai.entity.User;
import com.quizai.repository.QuizAttemptRepository;
import com.quizai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class LeaderboardService {

    private final QuizAttemptRepository attemptRepository;
    private final UserRepository userRepository;

    /**
     * Get global leaderboard (top 50 users by average score)
     */
    public LeaderboardResponse getGlobalLeaderboard(Long currentUserId) {

        List<Object[]> rows = attemptRepository.findLeaderboardData(PageRequest.of(0, 50));

        List<LeaderboardResponse.LeaderboardEntry> entries = new ArrayList<>();

        int rank = 1;
        Integer currentUserRank = null;
        Double currentUserScore = 0.0;

        for (Object[] row : rows) {
            Long userId = (Long) row[0];
            Double avgScore = row[1] != null ? ((Number) row[1]).doubleValue() : 0.0;

            // Get user details
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                log.warn("User with ID {} not found in leaderboard query", userId);
                continue;
            }

            // Create entry with 'name' field (frontend expects 'name')
            LeaderboardResponse.LeaderboardEntry entry = LeaderboardResponse.LeaderboardEntry.builder()
                    .rank(rank)
                    .userId(user.getId())
                    .name(user.getName())  // ✅ CHANGED from userName to name
                    .profilePicture(user.getProfilePicture())
                    .score(Math.round(avgScore * 10.0) / 10.0)
                    .totalAttempts(user.getAttempts() != null ? user.getAttempts().size() : 0)
                    .build();

            entries.add(entry);

            // Check if this is the current user
            if (userId.equals(currentUserId)) {
                currentUserRank = rank;
                currentUserScore = entry.getScore();
            }

            rank++;
        }

        // Build response with currentUserId
        return LeaderboardResponse.builder()
                .entries(entries)
                .currentUserRank(currentUserRank)
                .currentUserScore(currentUserScore)
                .currentUserId(currentUserId)  // ✅ ADDED
                .totalParticipants((long) rows.size())
                .build();
    }

    /**
     * Get leaderboard for a specific quiz
     */
    public LeaderboardResponse getQuizLeaderboard(Long quizId, Long currentUserId) {

        List<QuizAttempt> attempts = attemptRepository.findByQuizIdOrderByScore(
                quizId,
                PageRequest.of(0, 50));

        List<LeaderboardResponse.LeaderboardEntry> entries = new ArrayList<>();

        int rank = 1;
        Integer currentUserRank = null;
        Double currentUserScore = 0.0;

        for (QuizAttempt attempt : attempts) {
            User user = attempt.getUser();
            
            // Create entry with 'name' field (frontend expects 'name')
            LeaderboardResponse.LeaderboardEntry entry = LeaderboardResponse.LeaderboardEntry.builder()
                    .rank(rank)
                    .userId(user.getId())
                    .name(user.getName())  // ✅ CHANGED from userName to name
                    .profilePicture(user.getProfilePicture())
                    .score(attempt.getScore() != null ? attempt.getScore() : 0.0)
                    .totalAttempts(user.getAttempts() != null
                            ? user.getAttempts().size()
                            : 0)
                    .build();

            entries.add(entry);

            // Check if this is the current user
            if (user.getId().equals(currentUserId)) {
                currentUserRank = rank;
                currentUserScore = entry.getScore();
            }

            rank++;
        }

        // Build response with currentUserId
        return LeaderboardResponse.builder()
                .entries(entries)
                .currentUserRank(currentUserRank)
                .currentUserScore(currentUserScore)
                .currentUserId(currentUserId)  // ✅ ADDED
                .totalParticipants((long) attempts.size())
                .build();
    }
}