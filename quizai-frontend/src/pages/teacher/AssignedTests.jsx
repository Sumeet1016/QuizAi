import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { teacherApi } from "../../api/index.js";
import { PageLoader, EmptyState } from "../../components/ui/index.jsx";

export default function AssignedTests() {
  const [classrooms, setClassrooms] = useState([]);
  const [tests, setTests] = useState({});
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    teacherApi
      .getClassrooms()
      .then(async (r) => {
        const crs = r.data.data ?? r.data ?? [];
        setClassrooms(crs);
        const testMap = {};
        await Promise.all(
          crs.map(async (c) => {
            try {
              const tRes = await teacherApi.getClassroomTests(c.id);
              testMap[c.id] = tRes.data.data ?? tRes.data ?? [];
            } catch {
              testMap[c.id] = [];
            }
          }),
        );
        setTests(testMap);
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <PageLoader />;

  const allTests = Object.values(tests).flat();

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-black text-slate-900 dark:text-white">
        All Assigned Tests
      </h1>

      {allTests.length === 0 ? (
        <EmptyState
          emoji="📋"
          title="No tests assigned"
          description="Assign tests to your classrooms"
        />
      ) : (
        <div className="space-y-6">
          {classrooms.map((c) => {
            const classroomTests = tests[c.id] || [];
            if (classroomTests.length === 0) return null;
            return (
              <div key={c.id}>
                <h3 className="font-bold text-slate-800 dark:text-slate-100 mb-3">
                  {c.name}
                </h3>
                <div className="space-y-2">
                  {classroomTests.map((t) => (
                    <Link
                      key={t.id}
                      to={`/teacher/tests/${t.id}`}
                      className="card p-4 flex items-center justify-between hover:shadow-md transition-all block"
                    >
                      <div>
                        <p className="font-semibold text-slate-800 dark:text-slate-100">
                          {t.quizTitle}
                        </p>
                        <p className="text-xs text-slate-400">
                          Due: {new Date(t.dueDate).toLocaleString()}
                        </p>
                      </div>
                      <span className="text-sm font-semibold text-emerald-600">
                        {t.submittedCount}/{t.totalStudents} submitted
                      </span>
                    </Link>
                  ))}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
