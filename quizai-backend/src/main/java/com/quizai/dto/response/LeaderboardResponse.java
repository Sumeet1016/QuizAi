package com.quizai.dto.response;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaderboardResponse {
    private List<LeaderboardEntry> entries;
    private Integer currentUserRank;
    private Double currentUserScore;
    private Long currentUserId;
    private Long totalParticipants;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class LeaderboardEntry {
        private Integer rank;
        private Long userId;
        private String userName;
        private Long currentUserId;
        private String name;
        private String profilePicture;
        private Double score;
        private Integer totalAttempts;
    }
}
