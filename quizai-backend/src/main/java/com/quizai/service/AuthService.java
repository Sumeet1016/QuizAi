package com.quizai.service;

import com.quizai.dto.request.LoginRequest;
import com.quizai.dto.request.RegisterRequest;
import com.quizai.dto.request.ResetPasswordRequest;
import com.quizai.dto.response.AuthResponse;
import com.quizai.entity.User;
import com.quizai.entity.VerificationToken;
import com.quizai.entity.enums.Role;
import com.quizai.entity.enums.TokenType;
import com.quizai.exception.BadRequestException;
import com.quizai.exception.ConflictException;
import com.quizai.exception.ResourceNotFoundException;
import com.quizai.repository.UserRepository;
import com.quizai.repository.VerificationTokenRepository;
import com.quizai.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;

    @Value("${app.email-verification-expiry-hours:24}")
    private int emailVerifyExpiryHours;

    @Value("${app.password-reset-expiry-hours:1}")
    private int passwordResetExpiryHours;

    // ── REGISTER ─────────────────────────────────────────────────────────
    public String register(RegisterRequest request) {
        // 1. Check duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("An account with this email already exists");
        }

        // 2. Create user with hashed password
        User user = User.builder()
            .name(request.getName())
            .email(request.getEmail().toLowerCase().trim())
            .password(passwordEncoder.encode(request.getPassword()))
            .role(Role.valueOf(request.getRole()))
            .isVerified(false)
            .build();

        userRepository.save(user);

        // 3. Generate email verification token and send email
        String token = generateAndSaveToken(user, TokenType.EMAIL_VERIFY,
            emailVerifyExpiryHours);
        emailService.sendVerificationEmail(user.getEmail(), user.getName(), token);

        log.info("New student registered: {}", user.getEmail());
        return "Registration successful. Please check your email to verify your account.";
    }

    // ── LOGIN ────────────────────────────────────────────────────────────
    public AuthResponse login(LoginRequest request) {
        // Spring Security handles authentication (checks password + account status)
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getEmail().toLowerCase().trim(),
                request.getPassword()
            )
        );

        // Fetch full user for response building
        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
            .orElseThrow(() -> new ResourceNotFoundException("User", 0L));

        // Generate tokens
        String accessToken  = jwtTokenProvider.generateToken(authentication);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail());

        log.info("User logged in: {}", user.getEmail());

        return AuthResponse.builder()
            .token(accessToken)
            .refreshToken(refreshToken)
            .expiresIn(jwtTokenProvider.getExpirationMs())
            .user(toUserInfo(user))
            .build();
    }

    // ── VERIFY EMAIL ──────────────────────────────────────────────────────
    public String verifyEmail(String token) {
        VerificationToken vt = tokenRepository
            .findByTokenAndType(token, TokenType.EMAIL_VERIFY)
            .orElseThrow(() -> new BadRequestException("Invalid or expired verification link"));

        if (Boolean.TRUE.equals(vt.getIsUsed())) throw new BadRequestException("This link has already been used");
        if (vt.isExpired()) throw new BadRequestException("Verification link has expired. Request a new one.");

        // Mark user verified
        User user = vt.getUser();
        user.setIsVerified(true);
        userRepository.save(user);

        // Mark token used
        vt.setIsUsed(true);
        tokenRepository.save(vt);

        log.info("Email verified for: {}", user.getEmail());
        return "Email verified successfully. You can now log in.";
    }

    // ── FORGOT PASSWORD ───────────────────────────────────────────────────
    public String forgotPassword(String email) {
        // Always return success message to prevent email enumeration
        userRepository.findByEmail(email.toLowerCase()).ifPresent(user -> {
            // Delete any existing reset tokens for this user
            tokenRepository.deleteByUserIdAndType(user.getId(),
                TokenType.PASSWORD_RESET);

            String token = generateAndSaveToken(user,
                TokenType.PASSWORD_RESET, passwordResetExpiryHours);
            emailService.sendPasswordResetEmail(user.getEmail(), user.getName(), token);
            log.info("Password reset email sent to: {}", email);
        });

        return "If an account exists with that email, you will receive a password reset link.";
    }

    // ── RESET PASSWORD ────────────────────────────────────────────────────
    public String resetPassword(ResetPasswordRequest request) {
        VerificationToken vt = tokenRepository
            .findByTokenAndType(request.getToken(), TokenType.PASSWORD_RESET)
            .orElseThrow(() -> new BadRequestException("Invalid or expired reset link"));

        if (Boolean.TRUE.equals(vt.getIsUsed())) throw new BadRequestException("This link has already been used");
        if (vt.isExpired()) throw new BadRequestException("Reset link has expired. Request a new one.");

        User user = vt.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        vt.setIsUsed(true);
        tokenRepository.save(vt);

        log.info("Password reset for: {}", user.getEmail());
        return "Password reset successfully. You can now log in.";
    }

    // ── RESEND VERIFICATION EMAIL ─────────────────────────────────────────
    public String resendVerification(String email) {
        User user = userRepository.findByEmail(email.toLowerCase())
            .orElseThrow(() -> new ResourceNotFoundException("User", 0L));

        if (Boolean.TRUE.equals(user.getIsVerified())) throw new BadRequestException("Email is already verified");

        tokenRepository.deleteByUserIdAndType(user.getId(),
            TokenType.EMAIL_VERIFY);

        String token = generateAndSaveToken(user,
            TokenType.EMAIL_VERIFY, emailVerifyExpiryHours);
        emailService.sendVerificationEmail(user.getEmail(), user.getName(), token);

        return "Verification email resent successfully.";
    }

    // ── Internal helpers ──────────────────────────────────────────────────

    private String generateAndSaveToken(User user, TokenType type, int expiryHours) {
        String tokenValue = UUID.randomUUID().toString();

        VerificationToken vt = VerificationToken.builder()
            .user(user)
            .token(tokenValue)
            .type(type)
            .expiresAt(LocalDateTime.now().plusHours(expiryHours))
            .build();

        tokenRepository.save(vt);
        return tokenValue;
    }

    private AuthResponse.UserInfo toUserInfo(User user) {
        return AuthResponse.UserInfo.builder()
            .id(user.getId())
            .name(user.getName())
            .email(user.getEmail())
            .role(user.getRole())
            .profilePicture(user.getProfilePicture())
            .isVerified(user.getIsVerified())
            .build();
    }
}
