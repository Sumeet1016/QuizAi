package com.quizai.controller;

import com.quizai.dto.response.*;
import com.quizai.entity.User;
import com.quizai.repository.UserRepository;
import com.quizai.service.AnalyticsService;
import com.quizai.service.LeaderboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

// ═══════════════════════════════════════════════════════════════════════════
//  AnalyticsController — /api/analytics
// ═══════════════════════════════════════════════════════════════════════════
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Student dashboard stats and performance data")
@SecurityRequirement(name = "bearerAuth")
class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserRepository userRepository;

    /** GET /api/analytics/dashboard */
    @GetMapping("/dashboard")
    @Operation(summary = "Get student dashboard stats (attempts, score, rank, streak, weak topics)")
    public ResponseEntity<ApiResponse<DashboardResponse>> dashboard(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getDashboard(userId)));
    }

    private Long getUserId(UserDetails ud) {
        return userRepository.findByEmail(ud.getUsername()).map(User::getId).orElseThrow();
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  LeaderboardController — /api/leaderboard
// ═══════════════════════════════════════════════════════════════════════════
@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
@Tag(name = "Leaderboard", description = "Global and quiz-specific rankings")
@SecurityRequirement(name = "bearerAuth")
class LeaderboardController {

    private final LeaderboardService leaderboardService;
    private final UserRepository userRepository;

    /** GET /api/leaderboard */
    @GetMapping
    @Operation(summary = "Get global leaderboard (top students across all quizzes)")
    public ResponseEntity<ApiResponse<LeaderboardResponse>> global(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(
            ApiResponse.success(leaderboardService.getGlobalLeaderboard(userId)));
    }

    /** GET /api/leaderboard/quiz/{quizId} */
    @GetMapping("/quiz/{quizId}")
    @Operation(summary = "Get leaderboard for a specific quiz")
    public ResponseEntity<ApiResponse<LeaderboardResponse>> byQuiz(
            @PathVariable Long quizId,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(
            ApiResponse.success(leaderboardService.getQuizLeaderboard(quizId, userId)));
    }

    private Long getUserId(UserDetails ud) {
        return userRepository.findByEmail(ud.getUsername()).map(User::getId).orElseThrow();
    }
}
