import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { teacherApi, quizApi } from "../../api/index.js";
import { PageLoader } from "../../components/ui/index.jsx";

export default function TeacherDashboard() {
  const [classrooms, setClassrooms] = useState([]);
  const [questions, setQuestions] = useState([]);
  const [quizzes, setQuizzes] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      teacherApi.getClassrooms().catch(() => ({ data: { data: [] } })),
      teacherApi.getMyQuestions().catch(() => ({ data: { data: [] } })),
      quizApi
        .getAll({ size: 100 })
        .catch(() => ({ data: { data: { content: [] } } })),
    ])
      .then(([cRes, qRes, quizRes]) => {
        setClassrooms(cRes.data.data ?? cRes.data ?? []);
        setQuestions(qRes.data.data ?? qRes.data ?? []);
        const allQuizzes =
          quizRes.data.data?.content ?? quizRes.data?.data ?? [];
        setQuizzes(allQuizzes.filter((q) => q.published));
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <PageLoader />;

  const totalStudents = classrooms.reduce(
    (sum, c) => sum + (c.studentCount || 0),
    0,
  );

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-black text-slate-900 dark:text-white">
          Teacher Dashboard
        </h1>
        <p className="text-slate-500 text-sm mt-1">
          Welcome back! Manage your classrooms and tests.
        </p>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <div className="card p-6 text-center">
          <div className="text-3xl font-black text-primary-700 dark:text-primary-400">
            {classrooms.length}
          </div>
          <p className="text-sm text-slate-500 mt-1">Active Classrooms</p>
        </div>
        <div className="card p-6 text-center">
          <div className="text-3xl font-black text-emerald-600">
            {totalStudents}
          </div>
          <p className="text-sm text-slate-500 mt-1">Total Students</p>
        </div>
        <div className="card p-6 text-center">
          <div className="text-3xl font-black text-amber-500">
            {questions.length}
          </div>
          <p className="text-sm text-slate-500 mt-1">My Questions</p>
        </div>
        <div className="card p-6 text-center">
          <div className="text-3xl font-black text-violet-600">
            {quizzes.length}
          </div>
          <p className="text-sm text-slate-500 mt-1">Published Quizzes</p>
        </div>
      </div>

      {/* Published Quizzes */}
      {quizzes.length > 0 && (
        <div>
          <h2 className="text-lg font-bold text-slate-900 dark:text-white mb-3">
            📋 My Published Quizzes
          </h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {quizzes.map((q) => (
              <div
                key={q.id}
                className="card p-4 flex items-center justify-between"
              >
                <div>
                  <h4 className="font-semibold text-slate-800 dark:text-slate-100 text-sm">
                    {q.title}
                  </h4>
                  <p className="text-xs text-slate-400">
                    {q.totalQuestions} Q · {q.durationMinutes}m · {q.quizType}
                  </p>
                </div>
                <span className="badge bg-emerald-100 text-emerald-700 dark:bg-emerald-900/30 dark:text-emerald-400 text-xs">
                  Published
                </span>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Quick Actions */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Link
          to="/teacher/classrooms"
          className="card p-6 hover:shadow-md hover:-translate-y-0.5 transition-all"
        >
          <div className="flex items-center gap-4">
            <span className="text-3xl">🏫</span>
            <div>
              <h3 className="font-bold text-slate-900 dark:text-white">
                Manage Classrooms
              </h3>
              <p className="text-sm text-slate-400">
                Create and manage your classrooms
              </p>
            </div>
          </div>
        </Link>
        <Link
          to="/teacher/questions"
          className="card p-6 hover:shadow-md hover:-translate-y-0.5 transition-all"
        >
          <div className="flex items-center gap-4">
            <span className="text-3xl">📝</span>
            <div>
              <h3 className="font-bold text-slate-900 dark:text-white">
                Question Bank
              </h3>
              <p className="text-sm text-slate-400">
                Create and manage your questions
              </p>
            </div>
          </div>
        </Link>
        <Link
          to="/teacher/create-quiz"
          className="card p-6 hover:shadow-md hover:-translate-y-0.5 transition-all"
        >
          <div className="flex items-center gap-4">
            <span className="text-3xl">➕</span>
            <div>
              <h3 className="font-bold text-slate-900 dark:text-white">
                Create Quiz
              </h3>
              <p className="text-sm text-slate-400">
                Build quizzes from your questions
              </p>
            </div>
          </div>
        </Link>
      </div>
    </div>
  );
}
