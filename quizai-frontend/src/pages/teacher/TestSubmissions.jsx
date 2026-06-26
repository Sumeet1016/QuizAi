import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { teacherApi } from "../../api/index.js";
import { PageLoader } from "../../components/ui/index.jsx";
import clsx from "clsx";

export default function TestSubmissions() {
  const { testId } = useParams();
  const navigate = useNavigate();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    teacherApi
      .getTestSubmissions(testId)
      .then((r) => setData(r.data.data ?? r.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, [testId]);

  if (loading) return <PageLoader />;
  if (!data)
    return <p className="text-center text-slate-400 py-8">Test not found.</p>;

  return (
    <div className="space-y-5">
      <button
        onClick={() => navigate(-1)}
        className="text-sm text-primary-600 hover:underline"
      >
        ← Back
      </button>
      <h1 className="text-2xl font-black text-slate-900 dark:text-white">
        {data.quizTitle}
      </h1>
      <p className="text-slate-500 text-sm">
        Classroom: {data.classroomName} · Due:{" "}
        {new Date(data.dueDate).toLocaleString()}
      </p>

      <div className="flex gap-4 text-sm">
        <span className="font-semibold text-emerald-600">
          {data.submittedCount}/{data.totalStudents} Submitted
        </span>
        <span className="font-semibold text-red-500">
          {data.totalStudents - data.submittedCount} Pending
        </span>
      </div>

      <div className="table-wrapper">
        <table className="table">
          <thead>
            <tr>
              <th>Student</th>
              <th>Status</th>
              <th>Score</th>
              <th>Submitted</th>
            </tr>
          </thead>
          <tbody>
            {data.submissions?.map((s) => (
              <tr key={s.studentId}>
                <td>
                  <div className="flex items-center gap-3">
                    <div className="w-8 h-8 rounded-full bg-gradient-to-br from-primary-700 to-accent-500 flex items-center justify-center text-white font-bold text-xs">
                      {s.studentName?.[0] ?? "?"}
                    </div>
                    <span className="font-semibold text-slate-800 dark:text-slate-100">
                      {s.studentName}
                    </span>
                  </div>
                </td>
                <td>
                  <span
                    className={clsx(
                      "badge text-xs",
                      s.isSubmitted
                        ? "bg-emerald-100 text-emerald-700"
                        : "bg-red-100 text-red-700",
                    )}
                  >
                    {s.isSubmitted ? "Submitted" : "Pending"}
                  </span>
                </td>
                <td>
                  <span className="font-black text-slate-800 dark:text-slate-100">
                    {s.isSubmitted ? `${Math.round(s.percentage ?? 0)}%` : "—"}
                  </span>
                </td>
                <td className="text-xs text-slate-400">
                  {s.submittedAt
                    ? new Date(s.submittedAt).toLocaleString()
                    : "—"}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
