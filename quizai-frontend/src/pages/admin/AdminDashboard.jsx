import  {useState,useEffect } from "react";
import { PageLoader } from '../../components/ui'; 
import { EmptyState } from "../../components/ui"; 
import { adminApi } from "../../api";
import { StatCard } from "../../components/ui";
import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  BarChart,
  Bar,
  PieChart,
  Pie,
  Cell,
} from "recharts";
export default function AdminDashboard() {
  const [analytics, setAnalytics] = useState(null);
  const [loading, setLoading]     = useState(true);

  useEffect(() => {
    adminApi.getAnalytics()
      .then(r => setAnalytics(r.data.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <PageLoader />;

  const regData = Object.entries(analytics?.userRegistrationsByDate ?? {}).map(([date, count]) => ({
    date: date.slice(5), count
  }));

  const subjectData = Object.entries(analytics?.attemptsBySubject ?? {}).map(([name, count]) => ({ name, count }));

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-black text-slate-900 dark:text-white">Admin Dashboard 📊</h1>

      {/* Stats */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard icon="👥" label="Total Users"     value={analytics?.totalUsers     ?? 0} color="primary" />
        <StatCard icon="📋" label="Total Attempts"  value={analytics?.totalAttempts  ?? 0} color="success" />
        <StatCard icon="❓" label="Total Questions" value={analytics?.totalQuestions ?? 0} color="warning" />
        <StatCard icon="📝" label="Total Quizzes"   value={analytics?.totalQuizzes   ?? 0} color="danger"  />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Registrations chart */}
        <div className="card p-5">
          <h3 className="font-bold text-slate-800 dark:text-slate-100 mb-4">New Registrations (7 days)</h3>
          <ResponsiveContainer width="100%" height={180}>
            <LineChart data={regData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
              <XAxis dataKey="date" tick={{ fontSize: 11 }} />
              <YAxis tick={{ fontSize: 11 }} />
              <Tooltip contentStyle={{ borderRadius: 10 }} />
              <Line type="monotone" dataKey="count" stroke="#1d4ed8" strokeWidth={2} dot={{ r: 4 }} />
            </LineChart>
          </ResponsiveContainer>
        </div>

        {/* Attempts by subject */}
        <div className="card p-5">
          <h3 className="font-bold text-slate-800 dark:text-slate-100 mb-4">Attempts by Subject</h3>
          <ResponsiveContainer width="100%" height={180}>
            <BarChart data={subjectData} barSize={40}>
              <XAxis dataKey="name" tick={{ fontSize: 11 }} axisLine={false} tickLine={false} />
              <YAxis tick={{ fontSize: 11 }} axisLine={false} tickLine={false} />
              <Tooltip contentStyle={{ borderRadius: 10 }} />
              <Bar dataKey="count" fill="#1d4ed8" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}