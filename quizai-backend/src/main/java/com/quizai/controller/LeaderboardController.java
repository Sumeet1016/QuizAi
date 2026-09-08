package com.quizai.controller;

import com.quizai.dto.response.ApiResponse;
import com.quizai.dto.response.LeaderboardResponse;
import com.quizai.entity.User;
import com.quizai.repository.UserRepository;
import com.quizai.service.LeaderboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
@Tag(name = "Leaderboard", description = "Global and quiz-specific rankings")
@SecurityRequirement(name = "bearerAuth")
@Slf4j
public class LeaderboardController {

    private final LeaderboardService leaderboardService;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Get global leaderboard (top students across all quizzes)")
    public ResponseEntity<ApiResponse<LeaderboardResponse>> global(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getUserId(userDetails);
            LeaderboardResponse response = leaderboardService.getGlobalLeaderboard(userId);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            log.error("Error fetching global leaderboard: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch leaderboard data: " + e.getMessage()));
        }
    }

    @GetMapping("/quiz/{quizId}")
    @Operation(summary = "Get leaderboard for a specific quiz")
    public ResponseEntity<ApiResponse<LeaderboardResponse>> byQuiz(
            @PathVariable Long quizId,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getUserId(userDetails);
            LeaderboardResponse response = leaderboardService.getQuizLeaderboard(quizId, userId);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            log.error("Error fetching quiz leaderboard for quiz {}: {}", quizId, e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch quiz leaderboard data: " + e.getMessage()));
        }
    }

    private Long getUserId(UserDetails userDetails) {
        if (userDetails == null) {
            throw new RuntimeException("User not authenticated");
        }
        return userRepository.findByEmail(userDetails.getUsername())
                .map(User::getId)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + userDetails.getUsername()));
    }
}