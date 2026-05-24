package com.quizai.controller;

import com.quizai.dto.request.ForgotPasswordRequest;
import com.quizai.dto.request.LoginRequest;
import com.quizai.dto.request.RegisterRequest;
import com.quizai.dto.request.ResetPasswordRequest;
import com.quizai.dto.response.ApiResponse;
import com.quizai.dto.response.AuthResponse;
import com.quizai.entity.User;
import com.quizai.repository.UserRepository;
import com.quizai.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Register, login, email verify, password reset")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    // ── POST /api/auth/register ───────────────────────────────────────────
    @PostMapping("/register")
    @Operation(summary = "Register a new student account")
    public ResponseEntity<ApiResponse<String>> register(
            @Valid @RequestBody RegisterRequest request) {
        String message = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(message));
    }

    // ── POST /api/auth/login ──────────────────────────────────────────────
    @PostMapping("/login")
    @Operation(summary = "Login and receive JWT token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // ── GET /api/auth/verify-email?token=... ──────────────────────────────
    @GetMapping("/verify-email")
    @Operation(summary = "Verify email address via token")
    public ResponseEntity<ApiResponse<String>> verifyEmail(@RequestParam String token) {
        String message = authService.verifyEmail(token);
        return ResponseEntity.ok(ApiResponse.success(message));
    }

    // ── POST /api/auth/forgot-password ────────────────────────────────────
    @PostMapping("/forgot-password")
    @Operation(summary = "Request a password reset email")
    public ResponseEntity<ApiResponse<String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        String message = authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok(ApiResponse.success(message));
    }

    // ── POST /api/auth/reset-password ─────────────────────────────────────
    @PostMapping("/reset-password")
    @Operation(summary = "Reset password using token from email")
    public ResponseEntity<ApiResponse<String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        String message = authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success(message));
    }

    // ── POST /api/auth/resend-verification ────────────────────────────────
    @PostMapping("/resend-verification")
    @Operation(summary = "Resend email verification link")
    public ResponseEntity<ApiResponse<String>> resendVerification(
            @RequestParam String email) {
        String message = authService.resendVerification(email);
        return ResponseEntity.ok(ApiResponse.success(message));
    }

    // ── GET /api/auth/me ──────────────────────────────────────────────────
    @GetMapping("/me")
    @Operation(summary = "Get currently authenticated user profile")
    public ResponseEntity<ApiResponse<User>> me(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
            .orElseThrow();
        // Hide password in response
        user.setPassword(null);
        return ResponseEntity.ok(ApiResponse.success(user));
    }
}
