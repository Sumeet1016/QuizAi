# QuizAI Backend — Spring Boot API

> AI-powered Quiz Platform for NEET & JEE students.  
> Spring Boot 3.2 · Spring Security (JWT) · MySQL 8 · Redis · OpenAI API

---

## Quick Start (Local)

### Prerequisites
- Java 17+
- Maven 3.9+
- MySQL 8.0+
- Redis 7+
- Docker & Docker Compose (optional but recommended)

### Option A — Docker Compose (Recommended)

```bash
# 1. Clone the repository
git clone https://github.com/yourname/quizai.git
cd quizai

# 2. Configure environment
cp .env.example .env
# Edit .env and fill in DB_ROOT_PASSWORD, JWT_SECRET, OPENAI_API_KEY, etc.

# 3. Start everything
docker-compose up -d

# 4. Check logs
docker-compose logs -f backend

# 5. Open in browser
# Frontend:  http://localhost:3000
# Swagger:   http://localhost:8080/swagger-ui.html
# API Docs:  http://localhost:8080/v3/api-docs
```

### Option B — Run Locally Without Docker

```bash
# 1. Create MySQL database
mysql -u root -p
CREATE DATABASE quizai_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
source init.sql;

# 2. Start Redis
redis-server

# 3. Set environment variables (or edit application.yml)
export DB_URL=jdbc:mysql://localhost:3306/quizai_db
export DB_USERNAME=root
export DB_PASSWORD=yourpassword
export JWT_SECRET=your-secret-key-here-at-least-32-characters
export OPENAI_API_KEY=sk-proj-...
export MAIL_USERNAME=your@gmail.com
export MAIL_PASSWORD=your-app-password

# 4. Build and run
cd quizai-backend
mvn spring-boot:run
```

---

## Project Structure

```
quizai-backend/
├── src/main/java/com/quizai/
│   ├── QuizAiApplication.java        ← Entry point
│   ├── config/
│   │   ├── SecurityConfig.java       ← JWT + CORS + route security
│   │   ├── AppConfig.java            ← WebClient, ObjectMapper, Async
│   │   ├── RedisConfig.java          ← Cache configuration
│   │   └── OpenApiConfig.java        ← Swagger UI setup
│   ├── controller/                   ← REST endpoints (one file per domain)
│   ├── service/                      ← Business logic
│   ├── repository/                   ← JPA repositories
│   ├── entity/                       ← JPA entities (DB tables)
│   ├── dto/request/                  ← Incoming request bodies
│   ├── dto/response/                 ← API response shapes
│   ├── security/                     ← JWT filter, UserDetailsService
│   └── exception/                    ← Custom exceptions + global handler
└── src/test/                         ← JUnit 5 + Mockito tests
```

---

## API Reference

All endpoints are documented at `/swagger-ui.html` when the server is running.

### Authentication
| Method | Endpoint | Auth |
|--------|----------|------|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/auth/verify-email?token=` | Public |
| POST | `/api/auth/forgot-password` | Public |
| POST | `/api/auth/reset-password` | Public |
| GET | `/api/auth/me` | JWT Required |

### Quizzes
| Method | Endpoint | Auth |
|--------|----------|------|
| GET | `/api/quizzes` | JWT |
| GET | `/api/quizzes/{id}` | JWT |
| GET | `/api/quizzes/mock` | JWT |
| POST | `/api/quizzes` | Admin |
| PUT | `/api/quizzes/{id}/publish` | Admin |
| DELETE | `/api/quizzes/{id}` | Admin |

### Attempts
| Method | Endpoint | Auth |
|--------|----------|------|
| POST | `/api/attempts/start/{quizId}` | JWT |
| POST | `/api/attempts/{id}/submit` | JWT |
| GET | `/api/attempts/{id}/result` | JWT |
| GET | `/api/attempts/history` | JWT |

### AI Generation
| Method | Endpoint | Auth |
|--------|----------|------|
| POST | `/api/ai/generate` | JWT |
| POST | `/api/ai/preview` | JWT |

### Analytics
| Method | Endpoint | Auth |
|--------|----------|------|
| GET | `/api/analytics/dashboard` | JWT |
| GET | `/api/leaderboard` | JWT |
| GET | `/api/leaderboard/quiz/{id}` | JWT |

### Admin
| Method | Endpoint | Auth |
|--------|----------|------|
| GET | `/api/admin/users` | Admin |
| PUT | `/api/admin/users/{id}/ban` | Admin |
| PUT | `/api/admin/users/{id}/unban` | Admin |
| GET | `/api/admin/analytics` | Admin |

---

## Authentication Flow

```
1. POST /api/auth/login  →  { token: "eyJ...", expiresIn: 86400000 }
2. All subsequent requests include header:
      Authorization: Bearer eyJ...
3. Token expires after 24 hours — use refresh token to renew.
```

---

## Scoring Logic

NEET standard scoring:
- **Correct answer:** +4 marks
- **Wrong answer:** -1 mark  
- **Skipped:** 0 marks

Formula: `score = (correct × 4) - (wrong × 1)`

---

## Running Tests

```bash
# All tests
mvn test

# Specific class
mvn test -Dtest=AuthServiceTest

# With coverage report
mvn test jacoco:report
# Report at: target/site/jacoco/index.html
```

---

## Default Admin Credentials

| Field | Value |
|-------|-------|
| Email | `admin@quizai.in` |
| Password | `Admin@1234` |

> **Change the admin password immediately after first login!**

---

## Environment Variables Reference

| Variable | Required | Description |
|----------|----------|-------------|
| `DB_URL` | ✅ | MySQL JDBC connection string |
| `DB_USERNAME` | ✅ | MySQL username |
| `DB_PASSWORD` | ✅ | MySQL password |
| `JWT_SECRET` | ✅ | Signing key for JWT (min 32 chars) |
| `OPENAI_API_KEY` | ✅ | OpenAI API key for AI generation |
| `MAIL_USERNAME` | ✅ | SMTP email address |
| `MAIL_PASSWORD` | ✅ | SMTP app password |
| `REDIS_HOST` | ✅ | Redis hostname |
| `FRONTEND_URL` | ✅ | Frontend URL (for email links) |
| `JWT_EXPIRATION` | ❌ | Token TTL in ms (default: 86400000) |

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.2 |
| Security | Spring Security + JWT (jjwt 0.11) |
| ORM | Hibernate / Spring Data JPA |
| Database | MySQL 8.0 |
| Cache | Redis 7 (Spring Cache) |
| AI | OpenAI GPT-4o via WebClient |
| Email | Spring Mail (JavaMailSender) |
| Docs | SpringDoc OpenAPI 3 (Swagger UI) |
| Testing | JUnit 5 + Mockito + MockMvc |
| Build | Maven |
| Container | Docker + Docker Compose |
| CI/CD | GitHub Actions |
| Proxy | Nginx |
