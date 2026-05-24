package com.quizai.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Optional;
import java.util.concurrent.Executor;

// ═══════════════════════════════════════════════════════════════════════════
//  AppConfig  —  WebClient, ObjectMapper, Async thread pool, JPA Auditing
// ═══════════════════════════════════════════════════════════════════════════
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
class AppConfig {

    /**
     * WebClient.Builder — used by AIQuestionService to call OpenAI.
     * Spring Boot auto-configures one, but we expose it explicitly so we can
     * customise it (e.g. add codecs, timeouts) in one place.
     */
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    /**
     * ObjectMapper — configured to handle Java 8 date/time types (LocalDateTime).
     * Shared across the whole app.
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return mapper;
    }

    /**
     * Async thread pool — used by @Async email sending in EmailService.
     * Prevents email sends from blocking API threads.
     */
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("quizai-async-");
        executor.initialize();
        return executor;
    }

    /**
     * JPA Auditing — provides the current authenticated user's email
     * for @CreatedBy / @LastModifiedBy columns (if added).
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) return Optional.of("system");
            return Optional.of(auth.getName());
        };
    }
}

// ═══════════════════════════════════════════════════════════════════════════
//  RedisConfig  —  Cache TTL and serialization settings
// ═══════════════════════════════════════════════════════════════════════════
@Configuration
@EnableCaching
class RedisConfig {

    // Cache names and their TTL in seconds
    // Defined here for reference; actual TTL config is in application.yml
    // To set per-cache TTL, use RedisCacheManagerBuilderCustomizer bean.

    public static final String CACHE_DASHBOARD       = "dashboard";        // 5 min
    public static final String CACHE_QUIZ_LIST       = "quizList";         // 10 min
    public static final String CACHE_LEADERBOARD     = "globalLeaderboard";// 10 min
    public static final String CACHE_QUIZ_LEADERBOARD= "quizLeaderboard";  // 10 min
    public static final String CACHE_ADMIN_ANALYTICS = "adminAnalytics";   // 10 min

    /**
     * Customise TTL per cache bucket.
     * Uncomment and configure if you need different TTLs per cache.
     */
    /*
    @Bean
    public RedisCacheManagerBuilderCustomizer cacheManagerCustomizer() {
        return builder -> {
            RedisCacheConfiguration cfg5m = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                    .fromSerializer(new GenericJackson2JsonRedisSerializer()));

            RedisCacheConfiguration cfg10m = cfg5m.entryTtl(Duration.ofMinutes(10));

            builder
                .withCacheConfiguration(CACHE_DASHBOARD, cfg5m)
                .withCacheConfiguration(CACHE_QUIZ_LIST, cfg10m)
                .withCacheConfiguration(CACHE_LEADERBOARD, cfg10m)
                .withCacheConfiguration(CACHE_ADMIN_ANALYTICS, cfg10m);
        };
    }
    */
}
