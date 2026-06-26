import { useEffect, useState } from "react";
import { useParams, useNavigate, Link } from "react-router-dom";
import { studentClassroomApi } from "../../api/index.js";
import { PageLoader, EmptyState } from "../../components/ui/index.jsx";
import clsx from "clsx";

export default function StudentClassroomDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [classroom, setClassroom] = useState(null);
  const [tests, setTests] = useState([]);
  const [loading, setLoading] = useState(true);

 useEffect(() => {
   Promise.all([
     studentClassroomApi
       .getMyClassrooms()
       .catch(() => ({ data: { data: [] } })),
     studentClassroomApi
       .getClassroomTests(id)
       .catch(() => ({ data: { data: [] } })), // ← Changed
   ])
     .then(([cRes, tRes]) => {
       const classrooms = cRes.data.data ?? cRes.data ?? [];
       const found = classrooms.find((c) => c.id === parseInt(id));
       setClassroom(found || null);
       setTests(tRes.data.data ?? tRes.data ?? []); // ← This will now have data
     })
     .finally(() => setLoading(false));
 }, [id]);

 

  if (loading) return <PageLoader />;
  if (!classroom) {
    return (
      <EmptyState
        emoji="🔍"
        title="Classroom not found"
        description="You may not be enrolled in this classroom"
        action={
          <button
            onClick={() => navigate("/classrooms")}
            className="btn-primary"
          >
            Back to Classrooms
          </button>
        }
      />
    );
  }

  return (
    <div className="space-y-5">
      {/* Header */}
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <button
            onClick={() => navigate("/classrooms")}
            className="text-sm text-primary-600 hover:underline mb-2 block"
          >
            ← Back to Classrooms
          </button>
          <h1 className="text-2xl font-black text-slate-900 dark:text-white">
            {classroom.name}
          </h1>
          <p className="text-slate-500 text-sm">
            {classroom.subject} · Teacher: {classroom.teacherName}
          </p>
        </div>
      </div>

      {/* Assigned Tests */}
      <div>
        <h2 className="text-lg font-bold text-slate-900 dark:text-white mb-4">
          📋 Assigned Tests
        </h2>
        {tests.length === 0 ? (
          <EmptyState
            emoji="📝"
            title="No tests assigned yet"
            description="Your teacher hasn't assigned any tests to this classroom"
          />
        ) : (
          <div className="space-y-3">
            {tests.map((t) => {
              const isDue = new Date(t.dueDate) < new Date();
              return (
                <div key={t.id} className="card p-5">
                  <div className="flex items-start justify-between gap-4">
                    <div className="flex-1">
                      <h3 className="font-bold text-slate-900 dark:text-white">
                        {t.quizTitle}
                      </h3>
                      <div className="flex items-center gap-3 mt-2 text-xs text-slate-400">
                        <span>Due: {new Date(t.dueDate).toLocaleString()}</span>
                        <span
                          className={clsx(
                            "badge text-xs",
                            isDue
                              ? "bg-red-100 text-red-700"
                              : "bg-emerald-100 text-emerald-700",
                          )}
                        >
                          {isDue ? "Past Due" : "Active"}
                        </span>
                      </div>
                    </div>
                    <Link
                      to={`/quiz/${t.quizId}`}
                      className="btn-primary py-2 px-5 text-sm"
                    >
                      Take Test →
                    </Link>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
}
