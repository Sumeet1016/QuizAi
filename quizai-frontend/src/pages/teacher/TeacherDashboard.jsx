import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { teacherApi } from "../../api/index.js";
import { PageLoader } from "../../components/ui/index.jsx";

export default function TeacherDashboard() {
  const [classrooms, setClassrooms] = useState([]);
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      teacherApi.getClassrooms().catch(() => ({ data: { data: [] } })),
      teacherApi.getMyQuestions().catch(() => ({ data: { data: [] } })),
    ])
      .then(([cRes, qRes]) => {
        setClassrooms(cRes.data.data ?? cRes.data ?? []);
        setQuestions(qRes.data.data ?? qRes.data ?? []);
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
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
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
      </div>

      {/* Quick Actions */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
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
      </div>
    </div>
  );
}
