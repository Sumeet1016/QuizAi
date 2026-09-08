import { useState, useEffect } from "react";
import { analyticsApi } from "../../api/index.js";
import PageLoader from "../../components/ui/PageLoader.jsx";
import ScoreRing from "../../components/ui/ScoreRing.jsx";
import { SUBJECTS } from "../../utils/constants.js";
import {
  ResponsiveContainer,
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
} from "recharts";

function round(num) {
  return Math.round(num || 0);
}

export default function Performance() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    analyticsApi
        .performance()  // ✅ New endpoint
        .then((r) => {
            console.log("Performance data:", r.data);
            setData(r.data.data);
        })
        .catch((error) => {
            console.error("Error fetching performance data:", error);
        })
        .finally(() => setLoading(false));
}, []);

  if (loading) return <PageLoader />;

  const trendData = (data?.recentAttempts ?? [])
    .slice()
    .reverse()
    .map((a, i) => ({
      name: `Q${i + 1}`,
      score: round(a.percentage),
    }));

  const subjectData = SUBJECTS.map((s) => ({
    subject: s.name,
    score: round(data?.subjectWiseAvg?.[s.name] ?? 0),
    color: s.color,
  }));

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-black">📈 Performance Analytics</h1>

      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="card p-5 text-center">
          <ScoreRing percentage={round(data?.averageScore)} size={100} />
          <p className="text-xs mt-2">Average Score</p>
        </div>

        <div className="card p-5 text-center">
          <ScoreRing percentage={round(data?.bestScore)} size={100} />
          <p className="text-xs mt-2">Best Score</p>
        </div>

        <div className="card p-5 text-center">
          <div className="text-3xl font-bold">{data?.totalAttempts ?? 0}</div>
          <p className="text-xs mt-2">Attempts</p>
        </div>

        <div className="card p-5 text-center">
          <div className="text-3xl font-bold">{data?.streak ?? 0}</div>
          <p className="text-xs mt-2">Streak 🔥</p>
        </div>
      </div>

      {trendData.length > 0 && (
        <div className="card p-5">
          <h3 className="font-bold mb-4">Score Trend</h3>

          <ResponsiveContainer width="100%" height={200}>
            <AreaChart data={trendData}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="name" />
              <YAxis domain={[0, 100]} />
              <Tooltip />
              <Area type="monotone" dataKey="score" />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      )}
    </div>
  );
}
