# QuizAI Frontend — React + Vite + TailwindCSS

> AI-powered Quiz Platform UI for NEET & JEE students.  
> React 18 · Redux Toolkit · React Router 6 · TailwindCSS · Recharts

---

## Quick Start

```bash
# 1. Install dependencies
npm install

# 2. Configure environment
cp .env.example .env.local
# Edit VITE_API_BASE_URL to point to your backend

# 3. Start dev server (proxies /api to localhost:8080)
npm run dev

# 4. Open http://localhost:3000
```

---

## Folder Structure

```
src/
├── api/               ← All API calls (axios + backend endpoints)
│   └── index.js       ← authApi, quizApi, attemptApi, aiApi, adminApi…
├── store/             ← Redux Toolkit store
│   ├── store.js       ← configureStore()
│   └── slices/
│       ├── authSlice.js    ← login, logout, user state
│       ├── quizSlice.js    ← quiz list, filters, pagination
│       ├── attemptSlice.js ← active quiz, answers, result
│       └── uiSlice.js      ← sidebar, dark mode, modals
├── pages/
│   ├── auth/          ← Login, Register, ForgotPassword, ResetPassword, VerifyEmail
│   ├── student/       ← Dashboard, GenerateQuiz, QuizAttempt, QuizResult,
│   │                     History, Bookmarks, Performance, Leaderboard, Profile
│   ├── admin/         ← AdminDashboard, ManageUsers, ManageQuestions,
│   │                     ManageQuizzes, AdminAnalytics
│   └── common/        ← LandingPage, NotFoundPage, UnauthorizedPage
├── components/
│   ├── layout/        ← StudentLayout (sidebar), AdminLayout
│   └── ui/            ← Button, Modal, Loader, Badge, Pagination,
│                         StatCard, EmptyState, ScoreRing, ConfirmDialog
├── hooks/
│   └── index.js       ← useAuth, useTimer, usePagination, useTheme, useDebounce
├── utils/
│   ├── constants.js   ← API URL, subjects, quiz types, grade colours
│   └── formatters.js  ← formatTime, timeAgo, formatDate, toGrade, round
└── styles/
    └── index.css      ← Tailwind directives + custom component classes
```

---

## Key Pages

### Student Flow
1. **Landing** `/` → Register/Login
2. **Dashboard** `/dashboard` → Stats, charts, quick actions
3. **AI Generate** `/generate` → Paste notes → Live MCQs
4. **Browse Quizzes** `/quizzes` → Filter by subject, type, search
5. **Take Quiz** `/quiz/:id` → Timed attempt with question palette
6. **Result** `/result/:id` → Score, grade, answer review
7. **History** `/history` → Past attempts table
8. **Performance** `/performance` → Charts and analytics
9. **Leaderboard** `/leaderboard` → Global rankings
10. **Bookmarks** `/bookmarks` → Saved questions

### Admin Flow
- `/admin` — Platform analytics dashboard
- `/admin/users` — Manage/ban/unban users
- `/admin/questions` — Browse and delete questions
- `/admin/quizzes` — Publish/unpublish quizzes
- `/admin/analytics` — Charts and stats

---

## State Management

```
Redux Store
├── auth    → { user, token, isAuthenticated, loading, error }
├── quiz    → { quizzes, mockTests, pagination, filters, loading }
├── attempt → { attemptId, quizData, answers, currentIdx, result }
└── ui      → { sidebarOpen, darkMode, activeModal }
```

---

## Environment Variables

| Variable | Description |
|----------|-------------|
| `VITE_API_BASE_URL` | Backend API URL (e.g. `http://localhost:8080/api`) |
| `VITE_APP_NAME` | App display name |

---

## Build for Production

```bash
npm run build
# Output in dist/ — serve with any static server or Nginx
```

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | React 18 |
| Build tool | Vite 5 |
| Styling | TailwindCSS 3 |
| State | Redux Toolkit 2 |
| Routing | React Router 6 |
| HTTP | Axios |
| Charts | Recharts |
| Forms | React Hook Form |
| Toasts | React Hot Toast |
| Icons | React Icons |
