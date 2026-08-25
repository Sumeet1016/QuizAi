package com.quizai.controller;

import com.quizai.dto.response.*;
import com.quizai.entity.User;
import com.quizai.entity.enums.Role;
import com.quizai.repository.UserRepository;
import com.quizai.service.AnalyticsService;
import com.quizai.dto.response.AdminAnalyticsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
@Tag(name = "Admin", description = "Admin-only management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final UserRepository userRepository;
    private final AnalyticsService analyticsService;

    // ── GET /api/admin/users?page=0&size=20&search= ───────────────────────
    @GetMapping("/users")
    @Operation(summary = "List all users with search and pagination")
    public ResponseEntity<ApiResponse<PageResponse<UserSummaryResponse>>> listUsers(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<User> users = userRepository.searchUsers(
            search, PageRequest.of(page, size, Sort.by("createdAt").descending()));

        List<UserSummaryResponse> list = users.getContent().stream()
            .map(u -> UserSummaryResponse.builder()
                .id(u.getId())
                .name(u.getName())
                .email(u.getEmail())
                .role(u.getRole().name())
                .profilePicture(u.getProfilePicture())
                .verified(u.getIsVerified())
                .build())
            .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(
            PageResponse.<UserSummaryResponse>builder()
                .content(list)
                .pageNumber(users.getNumber())
                .pageSize(users.getSize())
                .totalElements(users.getTotalElements())
                .totalPages(users.getTotalPages())
                .last(users.isLast())
                .build()));
    }

    // ── GET /api/admin/users/{id} ─────────────────────────────────────────
    @GetMapping("/users/{id}")
    @Operation(summary = "Get a specific user's details")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> getUser(@PathVariable Long id) {
        User u = userRepository.findById(id)
            .orElseThrow(() -> new com.quizai.exception.ResourceNotFoundException("User", id));
        return ResponseEntity.ok(ApiResponse.success(
            UserSummaryResponse.builder()
                .id(u.getId()).name(u.getName()).email(u.getEmail())
                .role(u.getRole().name()).verified(u.getIsVerified())
                .profilePicture(u.getProfilePicture()).build()));
    }

    // ── PUT /api/admin/users/{id}/ban ─────────────────────────────────────
    @PutMapping("/users/{id}/ban")
    @Operation(summary = "Ban a user (prevent login)")
    public ResponseEntity<ApiResponse<String>> banUser(@PathVariable Long id) {
        User u = userRepository.findById(id)
            .orElseThrow(() -> new com.quizai.exception.ResourceNotFoundException("User", id));
        if (u.getRole() == Role.ADMIN || u.getRole() == Role.SUPER_ADMIN) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Cannot ban admin accounts"));
        }
        u.setIsBanned(true);
        userRepository.save(u);
        return ResponseEntity.ok(ApiResponse.success("User banned: " + u.getEmail()));
    }

    // ── PUT /api/admin/users/{id}/unban ───────────────────────────────────
    @PutMapping("/users/{id}/unban")
    @Operation(summary = "Unban a user (restore login access)")
    public ResponseEntity<ApiResponse<String>> unbanUser(@PathVariable Long id) {
        User u = userRepository.findById(id)
            .orElseThrow(() -> new com.quizai.exception.ResourceNotFoundException("User", id));
        u.setIsBanned(false);
        userRepository.save(u);
        return ResponseEntity.ok(ApiResponse.success("User unbanned: " + u.getEmail()));
    }

    // ── PUT /api/admin/users/{id}/role?role=ADMIN ─────────────────────────
    @PutMapping("/users/{id}/role")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Change a user's role (Super Admin only)")
    public ResponseEntity<ApiResponse<String>> changeRole(
            @PathVariable Long id, @RequestParam String role) {
        User u = userRepository.findById(id)
            .orElseThrow(() -> new com.quizai.exception.ResourceNotFoundException("User", id));
        try {
            u.setRole(Role.valueOf(role.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new com.quizai.exception.BadRequestException("Invalid role: " + role);
        }
        userRepository.save(u);
        return ResponseEntity.ok(ApiResponse.success(
            "Role updated to " + role + " for " + u.getEmail()));
    }

    // ── GET /api/admin/analytics ──────────────────────────────────────────
    @GetMapping("/analytics")
    @Operation(summary = "Get platform-wide analytics for admin dashboard")
    public ResponseEntity<ApiResponse<AdminAnalyticsResponse>> analytics() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getAdminAnalytics()));
    }
}
