import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { useSelector } from "react-redux";
import { analyticsApi } from "../../api/index.js";
import PageLoader from "../../components/ui/PageLoader.jsx"; // ✅ FIXED
import {
  StatCard,
  EmptyState,
  DifficultyBadge,
} from "../../components/ui/index.jsx";
import { formatDuration, timeAgo, round } from "../../utils/formatters.js";
import { SUBJECTS } from "../../utils/constants.js";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  RadarChart,
  PolarGrid,
  PolarAngleAxis,
  Radar,
  LineChart,
  Line,
  CartesianGrid,
} from "recharts";
import { selectUser } from "../../store/slices/authSlice.js";
import JoinClassroom from "./JoinClassroom.jsx";
import { studentClassroomApi } from "../../api/index.js";

export default function Dashboard() {
  const user = useSelector(selectUser);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [classrooms, setClassrooms] = useState([]);
  const [showClassrooms, setShowClassrooms] = useState(false);

  useEffect(() => {
    analyticsApi
        .dashboard()
        .then((r) => {
            console.log("Dashboard data:", r.data);
            setData(r.data.data);
        })
        .catch((error) => {
            console.error("Error fetching dashboard:", error);
        })
        .finally(() => setLoading(false));
}, []);



  useEffect(() => {
    studentClassroomApi
      .getMyClassrooms()
      .then((r) => setClassrooms(r.data.data ?? r.data ?? []))
      .catch(() => {});
  }, []);


  if (loading) return <PageLoader />;

  // Build chart data from subjectWiseAvg
  const subjectChart = SUBJECTS.map((s) => ({
    name: s.name.slice(0, 4),
    score: data?.subjectWiseAvg?.[s.name] ?? 0,
    fill: s.color,
  }));

  const radarData = SUBJECTS.map((s) => ({
    subject: s.name,
    A: data?.subjectWiseAvg?.[s.name] ?? 0,
    fullMark: 100,
  }));

  const greeting = () => {
    const h = new Date().getHours();
    if (h < 12) return "Good morning";
    if (h < 17) return "Good afternoon";
    return "Good evening";
  };

  const fetchClassrooms = () => {
    studentClassroomApi
      .getMyClassrooms()
      .then((r) => setClassrooms(r.data.data ?? r.data ?? []))
      .catch(() => {});
  };
  return (
    <div className="space-y-6">
      {/* ── Header ──────────────────────────────────────────────────── */}
      <div className="page-header">
        <div>
          <h1 className="text-2xl font-black text-slate-900 dark:text-white">
            {greeting()}, {user?.name?.split(" ")[0]}! 👋
          </h1>
          <p className="text-slate-500 text-sm mt-0.5">
            Here's your progress summary
          </p>
        </div>
        <div className="flex gap-3">
          <Link to="/generate" className="btn-primary">
            ✨ AI Generate Quiz
          </Link>
          <Link to="/quizzes" className="btn-secondary">
            Browse Quizzes
          </Link>
        </div>
      </div>

      {/* ── Stats row ────────────────────────────────────────────────── */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          icon="📋"
          label="Total Attempts"
          value={data?.totalAttempts ?? 0}
          delta="+3 this week"
          color="primary"
        />
        <StatCard
          icon="🎯"
          label="Average Score"
          value={`${round(data?.averageScore ?? 0)}%`}
          delta="+2.1% vs last week"
          color="success"
        />
        <StatCard
          icon="🏆"
          label="Global Rank"
          value={`#${data?.globalRank ?? "—"}`}
          delta="↑ 18 places"
          color="warning"
        />
        <StatCard
          icon="🔥"
          label="Study Streak"
          value={`${data?.streak ?? 0} days`}
          delta="Keep it up!"
          color="danger"
        />
      </div>

      {/* ── Charts row ───────────────────────────────────────────────── */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Bar chart — subject scores */}
        <div className="card p-5">
          <h3 className="font-bold text-slate-800 dark:text-slate-100 mb-4">
            Subject Performance
          </h3>
          <ResponsiveContainer width="100%" height={180}>
            <BarChart data={subjectChart} barSize={36}>
              <XAxis
                dataKey="name"
                tick={{ fontSize: 12 }}
                axisLine={false}
                tickLine={false}
              />
              <YAxis
                domain={[0, 100]}
                tick={{ fontSize: 11 }}
                axisLine={false}
                tickLine={false}
              />
              <Tooltip
                formatter={(v) => [`${v}%`, "Score"]}
                contentStyle={{
                  borderRadius: 12,
                  border: "none",
                  boxShadow: "0 4px 20px rgba(0,0,0,0.1)",
                }}
              />
              <Bar dataKey="score" radius={[6, 6, 0, 0]}>
                {subjectChart.map((entry, i) => (
                  <rect key={i} fill={entry.fill} />
                ))}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
        </div>

        {/* Radar chart — subject coverage */}
        <div className="card p-5">
          <h3 className="font-bold text-slate-800 dark:text-slate-100 mb-4">
            Skill Radar
          </h3>
          <ResponsiveContainer width="100%" height={180}>
            <RadarChart data={radarData}>
              <PolarGrid stroke="#e2e8f0" />
              <PolarAngleAxis dataKey="subject" tick={{ fontSize: 11 }} />
              <Radar
                dataKey="A"
                stroke="#1d4ed8"
                fill="#1d4ed8"
                fillOpacity={0.15}
                strokeWidth={2}
              />
            </RadarChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* ── Bottom row ───────────────────────────────────────────────── */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Recent attempts */}
        <div className="card lg:col-span-2">
          <div className="flex items-center justify-between px-5 pt-5 pb-3 border-b border-slate-100 dark:border-slate-700">
            <h3 className="font-bold text-slate-800 dark:text-slate-100">
              Recent Attempts
            </h3>
            <Link
              to="/history"
              className="text-xs text-primary-600 hover:underline font-semibold"
            >
              View all →
            </Link>
          </div>
          {data?.recentAttempts?.length > 0 ? (
            <div>
              {data.recentAttempts.map((a, i) => {
                const subj = SUBJECTS.find((s) => s.name === a.subjectName);
                const pct = round(a.percentage);
                return (
                  <div
                    key={i}
                    className="flex items-center gap-4 px-5 py-3.5 border-b border-slate-50 dark:border-slate-700/50 last:border-0 hover:bg-slate-50 dark:hover:bg-slate-700/30 transition-colors"
                  >
                    <div
                      className="w-10 h-10 rounded-xl flex items-center justify-center text-xl shrink-0"
                      style={{ background: subj?.bg ?? "#f1f5f9" }}
                    >
                      {subj?.icon ?? "📝"}
                    </div>
                    <div className="flex-1 min-w-0">
                      <p className="text-sm font-semibold text-slate-800 dark:text-slate-100 truncate">
                        {a.quizTitle}
                      </p>
                      <p className="text-xs text-slate-400">
                        {a.subjectName} · {timeAgo(a.submittedAt)}
                      </p>
                    </div>
                    <div className="text-right shrink-0">
                      <p
                        className={`text-base font-black ${pct >= 70 ? "text-emerald-600" : pct >= 50 ? "text-amber-500" : "text-red-500"}`}
                      >
                        {pct}%
                      </p>
                      <Link
                        to={`/result/${a.attemptId}`}
                        className="text-xs text-primary-600 hover:underline"
                      >
                        Review
                      </Link>
                    </div>
                  </div>
                );
              })}
            </div>
          ) : (
            <EmptyState
              emoji="📝"
              title="No attempts yet"
              description="Take your first quiz to see results here"
            />
          )}
        </div>

        {/* Weak topics */}
        <div className="card p-5">
          <h3 className="font-bold text-slate-800 dark:text-slate-100 mb-4">
            ⚠️ Weak Topics
          </h3>
          {data?.weakTopics?.length > 0 ? (
            <div className="space-y-2">
              {data.weakTopics.map((t, i) => (
                <div
                  key={i}
                  className="flex items-center justify-between py-2 border-b border-slate-100 dark:border-slate-700 last:border-0"
                >
                  <span className="text-sm text-slate-700 dark:text-slate-300 font-medium">
                    {t}
                  </span>
                  <Link
                    to={`/quizzes?topic=${encodeURIComponent(t)}`}
                    className="text-xs px-2.5 py-1 rounded-lg bg-red-50 dark:bg-red-900/20 text-red-600 dark:text-red-400 font-semibold hover:bg-red-100 transition-colors"
                  >
                    Practice
                  </Link>
                </div>
              ))}
            </div>
          ) : (
            <EmptyState
              emoji="💪"
              title="No weak topics!"
              description="Keep practising to unlock insights"
            />
          )}

          <div className="mt-5 pt-4 border-t border-slate-100 dark:border-slate-700">
            <p className="text-xs font-semibold text-slate-500 uppercase tracking-wide mb-3">
              Quick Links
            </p>
            <div className="space-y-1.5">
              {[
                { to: "/generate", icon: "✨", label: "Generate AI Quiz" },
                {
                  to: "/quizzes?type=MOCK",
                  icon: "🎯",
                  label: "Full Mock Test",
                },
                { to: "/leaderboard", icon: "🏆", label: "Leaderboard" },
              ].map(({ to, icon, label }) => (
                <Link
                  key={to}
                  to={to}
                  className="flex items-center gap-2.5 px-3 py-2 rounded-lg text-sm text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-700 transition-colors font-medium"
                >
                  <span>{icon}</span>
                  {label}
                </Link>
              ))}
            </div>
          </div>
        </div>
      </div>

      {/* Classrooms Section */}
      <div className="card p-5 mb-6">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-lg font-bold text-slate-900 dark:text-white">
            📚 My Classrooms
          </h2>
          <button
            onClick={() => setShowClassrooms(!showClassrooms)}
            className="text-sm text-primary-600 hover:underline"
          >
            {showClassrooms ? "Hide" : `View (${classrooms.length})`}
          </button>
        </div>

        {/* Join Classroom */}
        <JoinClassroom onJoined={fetchClassrooms} />

        {/* Classroom List */}
        {showClassrooms &&
          (classrooms.length === 0 ? (
            <p className="text-sm text-slate-400 mt-4">
              You haven't joined any classrooms yet.
            </p>
          ) : (
            <div className="mt-4 space-y-2">
              {classrooms.map((c) => (
                <div
                  key={c.id}
                  className="flex items-center justify-between p-3 bg-slate-50 dark:bg-slate-800 rounded-lg"
                >
                  <div>
                    <p className="font-semibold text-slate-800 dark:text-slate-100 text-sm">
                      {c.name}
                    </p>
                    <p className="text-xs text-slate-400">
                      {c.subject} · {c.teacherName}
                    </p>
                  </div>
                  <span className="text-xs text-slate-400">
                    {c.studentCount ?? 0} students
                  </span>
                </div>
              ))}
            </div>
          ))}
      </div>

      {/* ── Subject cards ─────────────────────────────────────────────── */}
      <div>
        <h3 className="font-bold text-slate-800 dark:text-slate-100 mb-4">
          Browse by Subject
        </h3>
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
          {SUBJECTS.map((s) => (
            <Link
              key={s.id}
              to={`/quizzes?subjectId=${s.id}`}
              className="card p-5 hover:shadow-md hover:-translate-y-0.5 transition-all cursor-pointer group"
            >
              <div className="text-3xl mb-3">{s.icon}</div>
              <div className="font-bold text-slate-900 dark:text-slate-100 text-sm">
                {s.name}
              </div>
              <div className="text-xs text-slate-400 mt-1">
                {round(data?.subjectWiseAvg?.[s.name] ?? 0)}% avg score
              </div>
              <div className="mt-3 h-1.5 rounded-full bg-slate-100 dark:bg-slate-700">
                <div
                  className="h-full rounded-full transition-all duration-700"
                  style={{
                    width: `${data?.subjectWiseAvg?.[s.name] ?? 0}%`,
                    background: s.color,
                  }}
                />
              </div>
            </Link>
          ))}
        </div>
      </div>
    </div>
  );
}
