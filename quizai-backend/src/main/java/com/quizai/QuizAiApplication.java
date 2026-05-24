package com.quizai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * QuizAI — AI-Powered Quiz Platform for NEET & JEE
 * Entry point for the Spring Boot application.
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableScheduling
public class QuizAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuizAiApplication.class, args);
    }
}
