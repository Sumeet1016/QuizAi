package com.quizai.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3 configuration.
 * Access at: http://localhost:8080/swagger-ui.html
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title       = "QuizAI API",
        version     = "v1.0",
        description = "AI-powered Quiz Platform API for NEET & JEE students. "
                    + "All endpoints except /api/auth/** require a Bearer JWT token.",
        contact     = @Contact(name = "QuizAI Team", email = "support@quizai.in"),
        license     = @License(name = "MIT")
    ),
    servers = {
        @Server(url = "http://localhost:8080",  description = "Local Development"),
        @Server(url = "https://api.quizai.in", description = "Production")
    }
)
@SecurityScheme(
    name         = "bearerAuth",
    type         = SecuritySchemeType.HTTP,
    scheme       = "bearer",
    bearerFormat = "JWT",
    in           = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
    // All config is via annotations above — no beans needed.
}
