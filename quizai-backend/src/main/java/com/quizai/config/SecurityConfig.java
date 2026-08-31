package com.quizai.config;

import com.quizai.security.JwtAuthenticationFilter;
import com.quizai.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;

    // ── Public endpoints — no token required ──────────────────────────────
    private static final String[] PUBLIC_URLS = {
            "/api/auth/register",
            "/api/auth/login",
            "/api/auth/verify-email",
            "/api/auth/forgot-password",
            "/api/auth/reset-password",
            "/api/auth/resend-verification",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/actuator/health"
    };

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. Disable CSRF (stateless JWT, no sessions)
                .csrf(AbstractHttpConfigurer::disable)

                // 2. CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // 3. Stateless session
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 4. Route-level authorization
                .authorizeHttpRequests(auth -> auth
                        // ── Public (no auth) ─────────────────────────────────────
                        .requestMatchers(PUBLIC_URLS).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/subjects/**", "/api/chapters/**").permitAll()

                        // ── Admin only ───────────────────────────────────────────
                        .requestMatchers("/api/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN")

                        // ── Teacher routes ───────────────────────────────────────
                        .requestMatchers("/api/teacher/**").hasAnyRole("TEACHER", "ADMIN", "SUPER_ADMIN")

                        // ── Student classroom routes ─────────────────────────────
                        .requestMatchers("/api/student/classrooms/**")
                        .hasAnyRole("STUDENT", "TEACHER", "ADMIN", "SUPER_ADMIN")
                        .requestMatchers("/api/student/test-submissions/**")
                        .hasAnyRole("STUDENT", "TEACHER", "ADMIN", "SUPER_ADMIN")

                        // ── Question management (create/update/delete) ───────────
                        .requestMatchers(HttpMethod.POST, "/api/questions")
                        .hasAnyRole("ADMIN", "SUPER_ADMIN", "TEACHER")
                        .requestMatchers(HttpMethod.PUT, "/api/questions/**")
                        .hasAnyRole("ADMIN", "SUPER_ADMIN", "TEACHER")
                        .requestMatchers(HttpMethod.DELETE, "/api/questions/**")
                        .hasAnyRole("ADMIN", "SUPER_ADMIN", "TEACHER")

                        // ── Quiz management (create/update/delete) ───────────────
                        .requestMatchers(HttpMethod.POST, "/api/quizzes").hasAnyRole("ADMIN", "SUPER_ADMIN", "TEACHER")
                        .requestMatchers(HttpMethod.PUT, "/api/quizzes/**")
                        .hasAnyRole("ADMIN", "SUPER_ADMIN", "TEACHER")
                        .requestMatchers(HttpMethod.DELETE, "/api/quizzes/**")
                        .hasAnyRole("ADMIN", "SUPER_ADMIN", "TEACHER")

                        // ── Read-only access (all authenticated users) ───────────
                        .requestMatchers(HttpMethod.GET, "/api/questions/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/quizzes/**").authenticated()

                        // ── Analytics & leaderboard (all authenticated) ──────────
                        .requestMatchers("/api/analytics/**", "/api/leaderboard/**").authenticated()

                        // ── Attempts (all authenticated) ─────────────────────────
                        .requestMatchers("/api/attempts/**").authenticated()

                        // ── Bookmarks & notifications (all authenticated) ────────
                        .requestMatchers("/api/bookmarks/**", "/api/notifications/**").authenticated()

                        // ── AI endpoints (all authenticated) ─────────────────────
                        .requestMatchers("/api/ai/**").authenticated()

                        // ── Everything else requires authentication ──────────────
                        .anyRequest().authenticated())

                // 5. JWT filter before standard auth filter
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ── Password encoder (BCrypt, strength 12) ────────────────────────────
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    // ── Auth manager (used by AuthService to authenticate login) ─────────
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ── DAO provider wires UserDetailsService + PasswordEncoder ──────────
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // ── CORS — allow frontend origin ──────────────────────────────────────
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("http://localhost:3000","https://quiz-ai-wheat.vercel.app", "https://*.quizai.in"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}