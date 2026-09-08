# 🚀 QuizAI — AI-Powered Quiz & Exam Preparation Platform

QuizAI is a full-stack **AI-powered learning platform** designed to help students prepare for competitive examinations such as **NEET and JEE**.

The platform allows students to generate quizzes from study material, attempt timed quizzes, track their performance, review previous attempts, bookmark questions, and compare their performance through analytics and leaderboards.

It is built using **React + Vite** on the frontend and **Java Spring Boot** on the backend, with JWT-based authentication, MySQL persistence, REST APIs, and AI-powered question generation.

---

## 🌐 Live Demo

🔗 **QuizAI:** https://quiz-ai-wheat.vercel.app/dashboard

> 🎯 The application is deployed and can be accessed through the live demo above.

---

## ✨ Key Features

### 👨‍🎓 Student Features

* 🔐 User registration and authentication
* ✉️ Email verification and password reset
* 📊 Personalized student dashboard
* 🤖 AI-powered quiz generation from study material
* 🔎 Browse and filter available quizzes
* ⏱️ Timed quiz attempts
* 📝 Question navigation and answer tracking
* ✅ Automatic quiz evaluation
* 📈 Detailed result and answer review
* 📚 Attempt history
* 📊 Performance analytics and charts
* 🔖 Question bookmarking
* 🏆 Global leaderboard
* 👤 Student profile management

### 🛡️ Admin Features

* 📊 Admin dashboard
* 👥 User management
* 🚫 Ban/unban users
* ❓ Question management
* 📝 Quiz management
* 📢 Publish/unpublish quizzes
* 📈 Platform analytics

---

## 🤖 AI-Powered Quiz Generation

QuizAI integrates an **LLM-powered generation service** to create multiple-choice questions from user-provided study material.

### 🔄 Generation Flow

```text
📚 Study Material
       ↓
💻 React Frontend
       ↓
⚙️ Spring Boot REST API
       ↓
🤖 AI Generation Service
       ↓
📝 Generated MCQs
       ↓
👀 Quiz Review
       ↓
⏱️ Quiz Attempt
       ↓
📊 Score & Performance Analytics
```

The backend currently uses the **Groq API with the Llama 3.3 70B model** for AI-powered question generation.

---

## 🛠️ Tech Stack

### 💻 Frontend

| Technology                          | Purpose                |
| ----------------------------------- | ---------------------- |
| ⚛️ React 18                         | User interface         |
| ⚡ Vite                              | Frontend build tool    |
| 🎨 Tailwind CSS                     | Styling                |
| 🔄 Redux Toolkit                    | State management       |
| 🧭 React Router                     | Client-side routing    |
| 🌐 Axios                            | REST API communication |
| 📊 Recharts                         | Analytics and charts   |
| 📝 React Hook Form                  | Form handling          |
| 🔔 React Hot Toast / React Toastify | Notifications          |
| 🎯 React Icons                      | UI icons               |

### ☕ Backend

| Technology                    | Purpose                        |
| ----------------------------- | ------------------------------ |
| ☕ Java 17                     | Backend language               |
| 🌱 Spring Boot 3.2            | Backend framework              |
| 🌐 Spring Web                 | REST APIs                      |
| 🗄️ Spring Data JPA           | Database persistence           |
| 🔄 Hibernate                  | ORM                            |
| 🔐 Spring Security            | Authentication & authorization |
| 🎟️ JWT                       | Stateless authentication       |
| 🐬 MySQL 8                    | Relational database            |
| 🌐 Spring WebFlux / WebClient | External API communication     |
| 📧 Spring Mail                | Email functionality            |
| ✅ Spring Validation           | Request validation             |
| 📖 SpringDoc OpenAPI          | API documentation              |
| 🧩 Lombok                     | Boilerplate reduction          |
| 🔄 MapStruct                  | DTO mapping                    |
| ⚡ Redis dependencies          | Caching/infrastructure         |
| 🧪 JUnit 5 / Mockito          | Testing                        |

### ☁️ DevOps & Deployment

* 🐳 Docker
* 🐳 Docker Compose
* 🌐 Nginx
* 📦 Maven
* 🔄 GitHub Actions
* ▲ Vercel
* ⚙️ Environment-based configuration

---

## 🏗️ System Architecture

```text
                    ┌──────────────────────┐
                    │      ⚛️ React UI     │
                    │  Vite + Tailwind CSS │
                    └──────────┬───────────┘
                               │
                               │ REST / JSON
                               ▼
                    ┌──────────────────────┐
                    │   ☕ Spring Boot API │
                    │                      │
                    │ Controllers          │
                    │ Services             │
                    │ Security / JWT      │
                    │ Repositories         │
                    └───────┬───────┬──────┘
                            │       │
                  ┌─────────┘       └──────────┐
                  ▼                            ▼
        ┌──────────────────┐          ┌─────────────────┐
        │   🐬 MySQL       │          │   🤖 AI Service │
        │   Application    │          │  Groq / Llama   │
        │      Data        │          │                 │
        └──────────────────┘          └─────────────────┘
```

---

## 🔐 Authentication & Security

QuizAI uses **Spring Security and JWT** for authentication and authorization.

### 🔄 Authentication Flow

```text
📝 Register / Login
        ↓
🔐 Spring Security
        ↓
🎟️ JWT Generated
        ↓
💾 JWT Stored by Client
        ↓
📨 Authorization: Bearer <token>
        ↓
🛡️ JWT Filter
        ↓
🔒 Protected REST API
```

The backend separates protected resources based on user roles, including **Student** and **Administrator** functionality.

---

## 📱 Main Application Flow

### 👨‍🎓 Student Flow

```text
🏠 Landing Page
      ↓
🔐 Register / Login
      ↓
📊 Dashboard
      ↓
🤖 Generate AI Quiz / Browse Quizzes
      ↓
▶️ Start Quiz
      ↓
⏱️ Timed Attempt
      ↓
📤 Submit Answers
      ↓
📊 Result & Answer Review
      ↓
📚 History / Performance / Leaderboard
```

### 🛡️ Admin Flow

```text
🔐 Admin Login
      ↓
📊 Admin Dashboard
      ├── 👥 Manage Users
      ├── ❓ Manage Questions
      ├── 📝 Manage Quizzes
      └── 📈 View Analytics
```

---

## 📂 Project Structure

```text
QuizAi/
│
├── 📁 quizai-frontend/
│   │
│   ├── 📁 src/
│   │   ├── 📁 api/
│   │   ├── 📁 components/
│   │   ├── 📁 hooks/
│   │   ├── 📁 pages/
│   │   │   ├── 📁 auth/
│   │   │   ├── 📁 student/
│   │   │   ├── 📁 admin/
│   │   │   └── 📁 common/
│   │   ├── 📁 store/
│   │   │   └── 📁 slices/
│   │   ├── 📁 styles/
│   │   └── 📁 utils/
│   │
│   ├── 🐳 Dockerfile
│   ├── 🌐 nginx.conf
│   ├── 📦 package.json
│   ├── ⚡ vite.config.js
│   ├── 🎨 tailwind.config.js
│   └── ▲ vercel.json
│
├── 📁 quizai-backend/
│   │
│   ├── 📁 src/
│   │   ├── 📁 main/
│   │   │   └── ☕ java/com/quizai/
│   │   │       ├── 📁 config/
│   │   │       ├── 📁 controller/
│   │   │       ├── 📁 dto/
│   │   │       ├── 📁 entity/
│   │   │       ├── 📁 exception/
│   │   │       ├── 📁 repository/
│   │   │       ├── 📁 security/
│   │   │       └── 📁 service/
│   │   │
│   │   └── 📁 test/
│   │
│   ├── 🐳 Dockerfile
│   ├── 🐳 docker-compose.yml
│   ├── 📦 pom.xml
│   └── 🗄️ init.sql
│
└── 📄 README.md
```

---

## 🔌 REST API

The backend exposes REST APIs under the `/api` prefix.

### 🔐 Authentication

| Method | Endpoint                    | Access           |
| ------ | --------------------------- | ---------------- |
| POST   | `/api/auth/register`        | 🌐 Public        |
| POST   | `/api/auth/login`           | 🌐 Public        |
| GET    | `/api/auth/verify-email`    | 🌐 Public        |
| POST   | `/api/auth/forgot-password` | 🌐 Public        |
| POST   | `/api/auth/reset-password`  | 🌐 Public        |
| GET    | `/api/auth/me`              | 🔒 Authenticated |

### 📝 Quizzes

| Method | Endpoint                    | Access           |
| ------ | --------------------------- | ---------------- |
| GET    | `/api/quizzes`              | 🔒 Authenticated |
| GET    | `/api/quizzes/{id}`         | 🔒 Authenticated |
| GET    | `/api/quizzes/mock`         | 🔒 Authenticated |
| POST   | `/api/quizzes`              | 🛡️ Admin        |
| PUT    | `/api/quizzes/{id}/publish` | 🛡️ Admin        |
| DELETE | `/api/quizzes/{id}`         | 🛡️ Admin        |

### ⏱️ Quiz Attempts

| Method | Endpoint                       | Access           |
| ------ | ------------------------------ | ---------------- |
| POST   | `/api/attempts/start/{quizId}` | 🔒 Authenticated |
| POST   | `/api/attempts/{id}/submit`    | 🔒 Authenticated |
| GET    | `/api/attempts/{id}/result`    | 🔒 Authenticated |
| GET    | `/api/attempts/history`        | 🔒 Authenticated |

### 🤖 AI

| Method | Endpoint           | Access           |
| ------ | ------------------ | ---------------- |
| POST   | `/api/ai/generate` | 🔒 Authenticated |
| POST   | `/api/ai/preview`  | 🔒 Authenticated |

### 📊 Analytics

| Method | Endpoint                     | Access           |
| ------ | ---------------------------- | ---------------- |
| GET    | `/api/analytics/dashboard`   | 🔒 Authenticated |
| GET    | `/api/leaderboard`           | 🔒 Authenticated |
| GET    | `/api/leaderboard/quiz/{id}` | 🔒 Authenticated |

---

## 🔄 State Management

The frontend uses **Redux Toolkit** to manage application state.

```text
🔄 Redux Store
│
├── 🔐 auth
│   ├── user
│   ├── token
│   └── authentication state
│
├── 📝 quiz
│   ├── quizzes
│   ├── filters
│   └── pagination
│
├── ⏱️ attempt
│   ├── active quiz
│   ├── answers
│   ├── current question
│   └── result
│
└── 🎨 ui
    ├── sidebar
    ├── theme
    └── modals
```

---

## ⚙️ Getting Started

### 📋 Prerequisites

Make sure the following are installed:

* ☕ Java 17+
* 📦 Maven 3.9+
* 🟢 Node.js
* 🐬 MySQL 8+
* 🔧 Git

🐳 Docker can also be used for the backend environment.

---

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/Sumeet1016/QuizAi.git
cd QuizAi
```

---

### 2️⃣ Backend Setup

Navigate to the backend:

```bash
cd quizai-backend
```

Configure the required environment variables:

```env
DB_URL=jdbc:mysql://localhost:3306/quizai_db
DB_USERNAME=root
DB_PASSWORD=your_password

JWT_SECRET=your_secure_jwt_secret

GROQ_API_KEY=your_groq_api_key

MAIL_USERNAME=your_email
MAIL_PASSWORD=your_email_app_password

FRONTEND_URL=http://localhost:5173
```

Create the database:

```sql
CREATE DATABASE quizai_db;
```

Start the Spring Boot application:

```bash
mvn spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

---

### 3️⃣ Frontend Setup

Open another terminal:

```bash
cd quizai-frontend
```

Install dependencies:

```bash
npm install
```

Create `.env.local`:

```env
VITE_API_BASE_URL=http://localhost:8080/api
VITE_APP_NAME=QuizAI
```

Start the development server:

```bash
npm run dev
```

The frontend will be available at:

```text
http://localhost:5173
```

---

## 🔑 Environment Variables

### 💻 Frontend

```env
VITE_API_BASE_URL=
VITE_APP_NAME=
```

### ☕ Backend

```env
DB_URL=
DB_USERNAME=
DB_PASSWORD=

JWT_SECRET=
JWT_EXPIRATION=
JWT_REFRESH=

GROQ_API_KEY=

MAIL_HOST=
MAIL_PORT=
MAIL_USERNAME=
MAIL_PASSWORD=

FRONTEND_URL=
APP_BASE_URL=
```

> ⚠️ **Security:** Never commit real API keys, database passwords, JWT secrets, or email credentials to the repository.

---

## 🧪 Testing

### Backend

Run the backend test suite:

```bash
mvn test
```

Run a specific test class:

```bash
mvn test -Dtest=AuthServiceTest
```

### Frontend

Run frontend tests:

```bash
npm run test
```

---

## 📦 Production Build

### Frontend

```bash
npm run build
```

The production build is generated inside:

```text
dist/
```

### Backend

```bash
mvn clean package
```

The generated Spring Boot JAR can then be deployed using a Java-compatible hosting environment or Docker.

---

## 🐳 Docker

The project includes Docker configuration for containerized development and deployment.

### Build Backend Image

```bash
cd quizai-backend
docker build -t quizai-backend .
```

### Using Docker Compose

```bash
docker-compose up -d
```

---

## 📖 API Documentation

QuizAI uses **SpringDoc OpenAPI** to provide interactive API documentation.

Once the backend is running:

```text
📖 Swagger UI
http://localhost:8080/swagger-ui.html

📄 OpenAPI Specification
http://localhost:8080/v3/api-docs
```

---

## ☁️ Deployment

QuizAI follows a separated full-stack deployment architecture:

```text
⚛️ React Frontend
        ↓
      ▲ Vercel
        ↓
☕ Spring Boot REST API
        ↓
🐬 MySQL Database
```

Environment variables are used to keep deployment-specific configuration separate from the application source code.

### 🌐 Current Deployment

| Component   | Platform        |
| ----------- | --------------- |
| ⚛️ Frontend | Vercel          |
| ☕ Backend   | Render          |
| 🐬 Database | Railway / MySQL |

🔗 **Live Application:** https://quiz-ai-wheat.vercel.app/dashboard

---

## 🎯 Why I Built QuizAI

Preparing for competitive examinations often involves switching between notes, question banks, mock tests, and performance tracking tools.

QuizAI brings these workflows into a **single platform** and adds AI-assisted quiz generation to make practice more flexible.

The project provided practical experience with:

* 💻 Full-stack application development
* 🌐 REST API design
* ☕ Spring Boot architecture
* 🔐 JWT authentication
* 🛡️ Role-based authorization
* 🗄️ Relational database design
* 🔄 Redux state management
* 🤖 AI API integration
* 📖 API documentation
* 🐳 Docker-based deployment
* 🔄 CI/CD workflows
* ☁️ Production deployment
* ⚙️ Environment configuration

---

## 🔮 Future Improvements

Potential improvements include:

* 🧠 Adaptive quizzes based on previous performance
* 🎯 Personalized study recommendations
* 📊 More detailed topic-level analytics
* 🤖 AI-generated explanations for incorrect answers
* 🔁 Spaced-repetition based revision
* 📚 More examination formats
* ⚡ Improved caching and performance optimization
* 🧪 Expanded automated test coverage

---

## 📜 License

This project is currently intended as a **personal/portfolio project**.

If you plan to reuse or distribute the project, please contact the repository owner first.

---

## 👨‍💻 Author

### Sumeet Yadav

🎓 Thakur College of Engineering & Technology, Mumbai

💻 **Full-Stack Developer | Java Backend | AI & Cloud**

🔗 **GitHub:** https://github.com/Sumeet1016

🚀 Built with React, Spring Boot, MySQL, JWT authentication, and AI-powered question generation.
