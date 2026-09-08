package com.quizai.controller;

import com.quizai.dto.response.AnalyticsResponse;
import com.quizai.dto.response.ApiResponse;
import com.quizai.entity.User;
import com.quizai.repository.UserRepository;
import com.quizai.service.AnalyticsService;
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
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Student dashboard stats and performance data")
@SecurityRequirement(name = "bearerAuth")
@Slf4j
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserRepository userRepository;

    @GetMapping("/dashboard")
    @Operation(summary = "Get student dashboard stats (attempts, score, rank, streak, weak topics)")
    public ResponseEntity<ApiResponse<AnalyticsResponse>> dashboard(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getUserId(userDetails);
            AnalyticsResponse response = analyticsService.getDashboard(userId);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            log.error("Error fetching dashboard data: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch dashboard data: " + e.getMessage()));
        }
    }

    @GetMapping("/performance")
    @Operation(summary = "Get detailed performance analytics")
    public ResponseEntity<ApiResponse<AnalyticsResponse>> performance(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getUserId(userDetails);
            AnalyticsResponse response = analyticsService.getDashboard(userId);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            log.error("Error fetching performance data: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch performance data: " + e.getMessage()));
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