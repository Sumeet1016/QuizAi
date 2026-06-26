import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { studentClassroomApi } from "../../api/index.js";
import { PageLoader, EmptyState } from "../../components/ui/index.jsx";
import JoinClassroom from "./JoinClassroom.jsx";

export default function MyClassrooms() {
  const [classrooms, setClassrooms] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchClassrooms = () => {
    setLoading(true);
    studentClassroomApi
      .getMyClassrooms()
      .then((r) => setClassrooms(r.data.data ?? r.data ?? []))
      .catch(() => {})
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchClassrooms();
  }, []);

  if (loading) return <PageLoader />;

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-black text-slate-900 dark:text-white">
        My Classrooms
      </h1>

      <JoinClassroom onJoined={fetchClassrooms} />

      {classrooms.length === 0 ? (
        <EmptyState
          emoji="📚"
          title="No classrooms yet"
          description="Join a classroom using the code shared by your teacher"
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {classrooms.map((c) => (
            <Link
              key={c.id}
              to={`/classrooms/${c.id}`}
              className="card p-5 hover:shadow-md hover:-translate-y-0.5 transition-all block cursor-pointer"
            >
              <div className="flex items-start gap-3">
                <div className="w-10 h-10 rounded-xl bg-primary-100 dark:bg-primary-900/30 flex items-center justify-center text-xl">
                  🏫
                </div>
                <div className="flex-1">
                  <h3 className="font-bold text-slate-900 dark:text-white">
                    {c.name}
                  </h3>
                  <p className="text-xs text-slate-400">{c.subject}</p>
                  <p className="text-xs text-slate-400 mt-1">
                    Teacher: {c.teacherName}
                  </p>
                  <p className="text-xs text-slate-400">
                    {c.studentCount ?? 0} students
                  </p>
                </div>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
