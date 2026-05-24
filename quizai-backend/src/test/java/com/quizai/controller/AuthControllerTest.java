package com.quizai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizai.config.SecurityConfig;
import com.quizai.dto.request.LoginRequest;
import com.quizai.dto.request.RegisterRequest;
import com.quizai.dto.response.AuthResponse;
import com.quizai.entity.enums.Role;
import com.quizai.security.CustomUserDetailsService;
import com.quizai.security.JwtAuthenticationFilter;
import com.quizai.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@DisplayName("AuthController Integration Tests (MockMvc)")
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private AuthService authService;
    @MockBean private com.quizai.repository.UserRepository userRepository;
    @MockBean private JwtAuthenticationFilter jwtAuthenticationFilter;
    @MockBean private CustomUserDetailsService customUserDetailsService;

    // ── REGISTER ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/auth/register - 201 Created on valid input")
    void register_validInput_returns201() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setName("Arjun Sharma");
        req.setEmail("arjun@example.com");
        req.setPassword("SecurePass@1");

        when(authService.register(any())).thenReturn("Registration successful. Please check your email.");

        mockMvc.perform(post("/api/auth/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data").value(org.hamcrest.Matchers.containsString("Registration successful")));
    }

    @Test
    @DisplayName("POST /api/auth/register - 400 Bad Request on invalid email")
    void register_invalidEmail_returns400() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setName("Arjun");
        req.setEmail("not-an-email");
        req.setPassword("SecurePass@1");

        mockMvc.perform(post("/api/auth/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("error"));
    }

    @Test
    @DisplayName("POST /api/auth/register - 400 Bad Request on short password")
    void register_shortPassword_returns400() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setName("Arjun");
        req.setEmail("arjun@example.com");
        req.setPassword("abc"); // too short

        mockMvc.perform(post("/api/auth/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest());
    }

    // ── LOGIN ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/auth/login - 200 OK with valid credentials")
    void login_validCredentials_returns200WithToken() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("arjun@example.com");
        req.setPassword("SecurePass@1");

        AuthResponse mockResponse = AuthResponse.builder()
            .token("mock.jwt.token")
            .refreshToken("mock.refresh")
            .expiresIn(86400000L)
            .user(AuthResponse.UserInfo.builder()
                .id(1L).name("Arjun Sharma")
                .email("arjun@example.com").role(Role.STUDENT).build())
            .build();

        when(authService.login(any())).thenReturn(mockResponse);

        mockMvc.perform(post("/api/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data.token").value("mock.jwt.token"))
            .andExpect(jsonPath("$.data.user.email").value("arjun@example.com"))
            .andExpect(jsonPath("$.data.user.role").value("STUDENT"));
    }

    @Test
    @DisplayName("POST /api/auth/login - 400 Bad Request on blank email")
    void login_blankEmail_returns400() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail(""); // blank
        req.setPassword("SomePass@1");

        mockMvc.perform(post("/api/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest());
    }

    // ── VERIFY EMAIL ──────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/auth/verify-email - 200 OK with valid token")
    void verifyEmail_validToken_returns200() throws Exception {
        when(authService.verifyEmail("valid-uuid")).thenReturn("Email verified successfully.");

        mockMvc.perform(get("/api/auth/verify-email")
                .param("token", "valid-uuid"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data").value("Email verified successfully."));
    }

    // ── PROTECTED ENDPOINT ────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/auth/me - 401 without authentication")
    void me_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "arjun@example.com", roles = "STUDENT")
    @DisplayName("GET /api/auth/me - 200 OK when authenticated")
    void me_authenticated_returns200() throws Exception {
        com.quizai.entity.User user = com.quizai.entity.User.builder()
            .id(1L).name("Arjun").email("arjun@example.com")
            .role(Role.STUDENT).build();

        when(userRepository.findByEmail("arjun@example.com"))
            .thenReturn(java.util.Optional.of(user));

        mockMvc.perform(get("/api/auth/me"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.email").value("arjun@example.com"));
    }
}
