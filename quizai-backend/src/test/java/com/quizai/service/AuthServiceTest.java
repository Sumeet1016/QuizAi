package com.quizai.service;

import com.quizai.dto.request.LoginRequest;
import com.quizai.dto.request.RegisterRequest;
import com.quizai.dto.response.AuthResponse;
import com.quizai.entity.User;
import com.quizai.entity.VerificationToken;
import com.quizai.entity.enums.Role;
import com.quizai.entity.enums.TokenType;
import com.quizai.exception.BadRequestException;
import com.quizai.exception.ConflictException;
import com.quizai.repository.UserRepository;
import com.quizai.repository.VerificationTokenRepository;
import com.quizai.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private VerificationTokenRepository tokenRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private EmailService emailService;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest validRegisterRequest;
    private User sampleUser;

    @BeforeEach
    void setUp() {
        validRegisterRequest = new RegisterRequest();
        validRegisterRequest.setName("Arjun Sharma");
        validRegisterRequest.setEmail("arjun@example.com");
        validRegisterRequest.setPassword("SecurePass@123");

        sampleUser = User.builder()
            .id(1L)
            .name("Arjun Sharma")
            .email("arjun@example.com")
            .password("$2a$12$hashedpassword")
            .role(Role.STUDENT)
            .isVerified(true)
            .build();
    }

    // ── REGISTER TESTS ────────────────────────────────────────────────────

    @Test
    @DisplayName("register() - success: new user saved, verification email sent")
    void register_success() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$12$hashed");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(tokenRepository.save(any(VerificationToken.class)))
            .thenReturn(new VerificationToken());

        String result = authService.register(validRegisterRequest);

        assertThat(result).contains("Registration successful");
        verify(userRepository, times(1)).save(any(User.class));
        verify(emailService, times(1))
            .sendVerificationEmail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("register() - fails: duplicate email throws ConflictException")
    void register_duplicateEmail_throwsConflictException() {
        when(userRepository.existsByEmail("arjun@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(validRegisterRequest))
            .isInstanceOf(ConflictException.class)
            .hasMessageContaining("already exists");

        verify(userRepository, never()).save(any());
        verify(emailService, never()).sendVerificationEmail(any(), any(), any());
    }

    // ── LOGIN TESTS ───────────────────────────────────────────────────────

    @Test
    @DisplayName("login() - success: returns JWT token and user info")
    void login_success() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("arjun@example.com");
        loginRequest.setPassword("SecurePass@123");

        Authentication mockAuth = mock(Authentication.class);
        when(authenticationManager.authenticate(any())).thenReturn(mockAuth);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(sampleUser));
        when(jwtTokenProvider.generateToken(any())).thenReturn("mock.jwt.token");
        when(jwtTokenProvider.generateRefreshToken(anyString())).thenReturn("mock.refresh.token");
        when(jwtTokenProvider.getExpirationMs()).thenReturn(86400000L);

        AuthResponse response = authService.login(loginRequest);

        assertThat(response.getToken()).isEqualTo("mock.jwt.token");
        assertThat(response.getUser().getEmail()).isEqualTo("arjun@example.com");
        assertThat(response.getUser().getRole()).isEqualTo(Role.STUDENT);
    }

    @Test
    @DisplayName("login() - fails: bad credentials throws exception")
    void login_badCredentials_throwsException() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("arjun@example.com");
        loginRequest.setPassword("WrongPassword");

        when(authenticationManager.authenticate(any()))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(loginRequest))
            .isInstanceOf(BadCredentialsException.class);
    }

    // ── VERIFY EMAIL TESTS ────────────────────────────────────────────────

    @Test
    @DisplayName("verifyEmail() - success: user marked verified, token marked used")
    void verifyEmail_success() {
        VerificationToken token = VerificationToken.builder()
            .token("valid-token-uuid")
            .type(TokenType.EMAIL_VERIFY)
            .user(sampleUser)
            .expiresAt(LocalDateTime.now().plusHours(1))
            .isUsed(false)
            .build();

        // Temporarily un-verify user for this test
        sampleUser.setIsVerified(false);

        when(tokenRepository.findByTokenAndType("valid-token-uuid",
            TokenType.EMAIL_VERIFY)).thenReturn(Optional.of(token));
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(tokenRepository.save(any(VerificationToken.class))).thenReturn(token);

        String result = authService.verifyEmail("valid-token-uuid");

        assertThat(result).contains("verified successfully");
        assertThat(sampleUser.getIsVerified()).isTrue();
        assertThat(token.getIsUsed()).isTrue();
    }

    @Test
    @DisplayName("verifyEmail() - fails: expired token throws BadRequestException")
    void verifyEmail_expiredToken_throwsBadRequest() {
        VerificationToken expiredToken = VerificationToken.builder()
            .token("expired-token")
            .type(TokenType.EMAIL_VERIFY)
            .user(sampleUser)
            .expiresAt(LocalDateTime.now().minusHours(1)) // already expired
            .isUsed(false)
            .build();

        when(tokenRepository.findByTokenAndType(anyString(), any()))
            .thenReturn(Optional.of(expiredToken));

        assertThatThrownBy(() -> authService.verifyEmail("expired-token"))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("expired");
    }

    @Test
    @DisplayName("verifyEmail() - fails: already-used token throws BadRequestException")
    void verifyEmail_usedToken_throwsBadRequest() {
        VerificationToken usedToken = VerificationToken.builder()
            .token("used-token")
            .type(TokenType.EMAIL_VERIFY)
            .user(sampleUser)
            .expiresAt(LocalDateTime.now().plusHours(1))
            .isUsed(true) // already used
            .build();

        when(tokenRepository.findByTokenAndType(anyString(), any()))
            .thenReturn(Optional.of(usedToken));

        assertThatThrownBy(() -> authService.verifyEmail("used-token"))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("already been used");
    }

    // ── FORGOT PASSWORD TESTS ─────────────────────────────────────────────

    @Test
    @DisplayName("forgotPassword() - always returns success message (prevents email enumeration)")
    void forgotPassword_alwaysReturnsSuccess() {
        // Case 1: email exists
        when(userRepository.findByEmail("exists@example.com"))
            .thenReturn(Optional.of(sampleUser));
        when(tokenRepository.save(any())).thenReturn(new VerificationToken());

        String msg1 = authService.forgotPassword("exists@example.com");
        assertThat(msg1).contains("If an account exists");

        // Case 2: email doesn't exist — still same message
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        String msg2 = authService.forgotPassword("ghost@example.com");
        assertThat(msg2).contains("If an account exists");
    }
}
