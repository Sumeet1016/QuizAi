package com.quizai.service;

import com.quizai.dto.response.LeaderboardResponse;
import com.quizai.entity.QuizAttempt;
import com.quizai.repository.QuizAttemptRepository;
import com.quizai.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeaderboardService {

    private final QuizAttemptRepository attemptRepository;
    private final UserRepository userRepository;

    public LeaderboardResponse getGlobalLeaderboard(Long currentUserId) {

        List<Object[]> rows = attemptRepository.findLeaderboardData(PageRequest.of(0, 50));

        List<LeaderboardResponse.LeaderboardEntry> entries = new ArrayList<>();

        int rank = 1;
        Integer currentUserRank = null;
        Double currentUserScore = 0.0;

        for (Object[] row : rows) {
            Long userId = (Long) row[0];
            Double avgScore = row[1] != null ? ((Number) row[1]).doubleValue() : 0.0;

            var user = userRepository.findById(userId).orElse(null);
            if (user == null)
                continue;

            LeaderboardResponse.LeaderboardEntry entry = LeaderboardResponse.LeaderboardEntry.builder()
                    .rank(rank)
                    .userId(user.getId())
                    .userName(user.getName())
                    .profilePicture(user.getProfilePicture())
                    .score(Math.round(avgScore * 10.0) / 10.0)
                    .totalAttempts(user.getAttempts() != null ? user.getAttempts().size() : 0)
                    .build();

            entries.add(entry);

            if (userId.equals(currentUserId)) {
                currentUserRank = rank;
                currentUserScore = entry.getScore();
            }

            rank++;
        }

        return LeaderboardResponse.builder()
                .entries(entries)
                .currentUserRank(currentUserRank)
                .currentUserScore(currentUserScore)
                .totalParticipants((long) rows.size())
                .build();
    }

    public LeaderboardResponse getQuizLeaderboard(Long quizId, Long currentUserId) {

        List<QuizAttempt> attempts = attemptRepository.findByQuizIdOrderByScore(
                quizId,
                PageRequest.of(0, 50));

        List<LeaderboardResponse.LeaderboardEntry> entries = new ArrayList<>();

        int rank = 1;
        Integer currentUserRank = null;
        Double currentUserScore = 0.0;

        for (QuizAttempt attempt : attempts) {

            LeaderboardResponse.LeaderboardEntry entry = LeaderboardResponse.LeaderboardEntry.builder()
                    .rank(rank)
                    .userId(attempt.getUser().getId())
                    .userName(attempt.getUser().getName())
                    .profilePicture(attempt.getUser().getProfilePicture())
                    .score(attempt.getScore() != null ? attempt.getScore() : 0.0)
                    .totalAttempts(attempt.getUser().getAttempts() != null
                            ? attempt.getUser().getAttempts().size()
                            : 0)
                    .build();

            entries.add(entry);

            if (attempt.getUser().getId().equals(currentUserId)) {
                currentUserRank = rank;
                currentUserScore = entry.getScore();
            }

            rank++;
        }

        return LeaderboardResponse.builder()
                .entries(entries)
                .currentUserRank(currentUserRank)
                .currentUserScore(currentUserScore)
                .totalParticipants((long) attempts.size())
                .build();
    }
}