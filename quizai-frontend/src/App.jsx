import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { useSelector } from 'react-redux';
import { useEffect } from 'react';

// Pages — Auth
import LoginPage          from './pages/auth/LoginPage.jsx';
import RegisterPage       from './pages/auth/RegisterPage.jsx';
import ForgotPasswordPage from './pages/auth/ForgotPasswordPage.jsx';
import ResetPasswordPage  from './pages/auth/ResetPasswordPage.jsx';
import VerifyEmailPage    from './pages/auth/VerifyEmailPage.jsx';

// Pages — Student
import Dashboard     from './pages/student/Dashboard.jsx';
import QuizList      from './pages/student/QuizList.jsx';
import GenerateQuiz  from './pages/student/GenerateQuiz.jsx';
import QuizAttempt   from './pages/student/QuizAttempt.jsx';
import QuizResult    from './pages/student/QuizResult.jsx';
import History       from './pages/student/History.jsx';
import Bookmarks     from './pages/student/Bookmarks.jsx';
import Performance   from './pages/student/Performance.jsx';
import Leaderboard   from './pages/student/Leaderboard.jsx';
import ProfilePage   from './pages/student/Profile.jsx';
import StudentClassroomDetail from './pages/student/ClassRoomDetail.jsx';
import MyClassrooms from "./pages/student/MyClassrooms.jsx";


// Pages — Admin
import AdminDashboard    from './pages/admin/AdminDashboard.jsx';
import ManageUsers       from './pages/admin/ManageUsers.jsx';
import ManageQuestions   from './pages/admin/ManageQuestions.jsx';
import ManageQuizzes     from './pages/admin/ManageQuizzes.jsx';
import AdminAnalytics    from './pages/admin/AdminAnalytics.jsx';

// Pages — Common
import LandingPage      from './pages/common/LandingPage.jsx';
import NotFoundPage     from './pages/common/NotFoundPage.jsx';
import UnauthorizedPage from './pages/common/UnauthorizedPage.jsx';

// Layouts
import StudentLayout from './components/layout/StudentLayout.jsx';
import AdminLayout   from './components/layout/AdminLayout.jsx';

//Teacher
import TeacherLayout from "./components/layout/TeacherLayout.jsx";
import TeacherDashboard from "./pages/teacher/TeacherDashboard.jsx";
import ClassroomList from "./pages/teacher/ClassroomList.jsx";
import ClassroomDetail from "./pages/teacher/ClassroomDetail.jsx";
import TestSubmissions from "./pages/teacher/TestSubmissions.jsx";
import TeacherQuestions from "./pages/teacher/TeacherQuestions.jsx";
import AssignedTests from "./pages/teacher/AssignedTests.jsx";
import CreateQuiz from "./pages/teacher/CreateQuiz.jsx";
import MyQuizzes from './pages/teacher/MyQuizzes.jsx';


// ── Guards ────────────────────────────────────────────────────────────────
function RequireAuth({ children }) {
  const isAuthenticated = useSelector((s) => s.auth.isAuthenticated);
  return isAuthenticated ? children : <Navigate to="/login" replace />;
}

function RequireAdmin({ children }) {
  const user = useSelector((s) => s.auth.user);
  const isAdmin = ['ADMIN', 'SUPER_ADMIN'].includes(user?.role);
  if (!user) return <Navigate to="/login" replace />;
  return isAdmin ? children : <Navigate to="/unauthorized" replace />;
}

function RedirectIfAuth({ children }) {
  const isAuthenticated = useSelector((s) => s.auth.isAuthenticated);
  const user = useSelector((s) => s.auth.user);
  if (isAuthenticated) {
    const dest = ['ADMIN', 'SUPER_ADMIN'].includes(user?.role) ? '/admin' : '/dashboard';
    return <Navigate to={dest} replace />;
  }
  return children;
}

// ── Apply saved dark mode on app load ─────────────────────────────────────
function ThemeInitializer() {
  useEffect(() => {
    const saved = localStorage.getItem('quizai_theme');
    if (saved === 'dark') document.documentElement.classList.add('dark');
  }, []);
  return null;
}
//Teacher guard
function RequireTeacher({ children }) {
  const user = useSelector((s) => s.auth.user);
  const isTeacher = user?.role === "TEACHER";
  if (!user) return <Navigate to="/login" replace />;
  return isTeacher ? children : <Navigate to="/unauthorized" replace />;
}

export default function App() {
  return (
    <BrowserRouter>
      <ThemeInitializer />
      <Routes>
        {/* Public */}
        <Route path="/" element={<LandingPage />} />
        <Route path="/unauthorized" element={<UnauthorizedPage />} />

        {/* Auth — redirect if already logged in */}
        <Route
          path="/login"
          element={
            <RedirectIfAuth>
              <LoginPage />
            </RedirectIfAuth>
          }
        />
        <Route
          path="/register"
          element={
            <RedirectIfAuth>
              <RegisterPage />
            </RedirectIfAuth>
          }
        />
        <Route path="/forgot-password" element={<ForgotPasswordPage />} />
        <Route path="/reset-password" element={<ResetPasswordPage />} />
        <Route path="/verify-email" element={<VerifyEmailPage />} />

        {/* Student — protected routes inside StudentLayout */}
        <Route
          path="/"
          element={
            <RequireAuth>
              <StudentLayout />
            </RequireAuth>
          }
        >
          <Route path="dashboard" element={<Dashboard />} />
          <Route path="quizzes" element={<QuizList />} />
          <Route path="generate" element={<GenerateQuiz />} />
          <Route path="quiz/:id" element={<QuizAttempt />} />
          <Route path="result/:id" element={<QuizResult />} />
          <Route path="history" element={<History />} />
          <Route path="bookmarks" element={<Bookmarks />} />
          <Route path="performance" element={<Performance />} />
          <Route path="leaderboard" element={<Leaderboard />} />
          <Route path="profile" element={<ProfilePage />} />
          <Route path="classrooms" element={<MyClassrooms />} />{" "}
          <Route
            path="classrooms/:id"
            element={<StudentClassroomDetail />}
          />{" "}
        </Route>

        {/* Admin — protected routes inside AdminLayout */}
        <Route
          path="/admin"
          element={
            <RequireAdmin>
              <AdminLayout />
            </RequireAdmin>
          }
        >
          <Route index element={<AdminDashboard />} />
          <Route path="users" element={<ManageUsers />} />
          <Route path="questions" element={<ManageQuestions />} />
          <Route path="quizzes" element={<ManageQuizzes />} />
          <Route path="analytics" element={<AdminAnalytics />} />
        </Route>

        {/* Teacher — protected routes inside TeacherLayout */}
        <Route
          path="/teacher"
          element={
            <RequireTeacher>
              <TeacherLayout />
            </RequireTeacher>
          }
        >
          <Route index element={<TeacherDashboard />} />
          <Route path="classrooms" element={<ClassroomList />} />
          <Route path="classrooms/:id" element={<ClassroomDetail />} />
          <Route path="tests/:testId" element={<TestSubmissions />} />
          <Route path="questions" element={<TeacherQuestions />} />
          <Route path="tests" element={<AssignedTests />} />
          <Route path="create-quiz" element={<CreateQuiz />} />
          <Route path="quizzes" element={<MyQuizzes />} />
        </Route>

        {/* 404 */}
        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </BrowserRouter>
  );
}
