import { useEffect, useState } from "react";
import { quizApi } from "../../api/index.js";
import { PageLoader, EmptyState } from "../../components/ui/index.jsx";
import { Link } from "react-router-dom";

export default function MyQuizzes() {
  const [quizzes, setQuizzes] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    quizApi
      .getAll({ size: 100 })
      .then((r) => {
        const allQuizzes = r.data.data.content ?? [];
        // Filter quizzes created by this teacher (if you have createdBy field)
        setQuizzes(allQuizzes);
      })
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <PageLoader />;

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-black text-slate-900 dark:text-white">
        My Published Quizzes
      </h1>

      {quizzes.length === 0 ? (
        <EmptyState
          emoji="📋"
          title="No quizzes yet"
          description="Create a quiz from your questions"
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {quizzes
            .filter((q) => q.published)
            .map((q) => (
              <div key={q.id} className="card p-5">
                <h3 className="font-bold text-slate-900 dark:text-white">
                  {q.title}
                </h3>
                <p className="text-xs text-slate-400 mt-1">
                  {q.totalQuestions} questions · {q.durationMinutes} min ·{" "}
                  {q.quizType}
                </p>
                <div className="flex items-center gap-2 mt-3">
                  <span
                    className={`badge text-xs ${q.published ? "bg-emerald-100 text-emerald-700" : "bg-amber-100 text-amber-700"}`}
                  >
                    {q.published ? "Published" : "Draft"}
                  </span>
                </div>
              </div>
            ))}
        </div>
      )}
    </div>
  );
}
