import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { teacherApi, quizApi } from "../../api/index.js";
import { PageLoader } from "../../components/ui/index.jsx";
import toast from "react-hot-toast";
import clsx from "clsx";

export default function ClassroomDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [classroom, setClassroom] = useState(null);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState("students");
  const [tests, setTests] = useState([]);
  const [leaderboard, setLeaderboard] = useState([]);

  // Assign test form
  const [showAssignForm, setShowAssignForm] = useState(false);
  const [quizzes, setQuizzes] = useState([]);
  const [assignForm, setAssignForm] = useState({ quizId: "", dueDate: "" });

  useEffect(() => {
    teacherApi
      .getClassroom(id)
      .then((r) => setClassroom(r.data.data ?? r.data))
      .catch(() => {
        toast.error("Classroom not found");
        navigate("/teacher/classrooms");
      })
      .finally(() => setLoading(false));
  }, [id]);

  useEffect(() => {
    if (activeTab === "tests") {
      teacherApi
        .getClassroomTests(id)
        .then((r) => setTests(r.data.data ?? r.data ?? []))
        .catch(() => {});
      quizApi
        .getAll({ size: 100 })
        .then((r) => setQuizzes(r.data.data.content ?? []))
        .catch(() => {});
    }
    if (activeTab === "leaderboard") {
      teacherApi
        .getClassroomLeaderboard(id)
        .then((r) => setLeaderboard(r.data.data ?? r.data ?? []))
        .catch(() => {});
    }
  }, [activeTab, id]);

  const handleAssignTest = async (e) => {
    e.preventDefault();
    try {
      await teacherApi.assignTest({
        quizId: parseInt(assignForm.quizId),
        classroomId: parseInt(id),
        dueDate: new Date(assignForm.dueDate).toISOString(),
      });
      toast.success("Test assigned!");
      setShowAssignForm(false);
      setAssignForm({ quizId: "", dueDate: "" });
      teacherApi.getClassroomTests(id).then((r) => setTests(r.data.data ?? []));
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to assign test");
    }
  };

  if (loading) return <PageLoader />;
  if (!classroom) return null;

  const tabs = [
    { key: "students", label: `Students (${classroom.studentCount ?? 0})` },
    { key: "tests", label: "Assigned Tests" },
    { key: "leaderboard", label: "Leaderboard" },
  ];

  return (
    <div className="space-y-5">
      {/* Header */}
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <button
            onClick={() => navigate("/teacher/classrooms")}
            className="text-sm text-primary-600 hover:underline mb-2 block"
          >
            ← Back to Classrooms
          </button>
          <h1 className="text-2xl font-black text-slate-900 dark:text-white">
            {classroom.name}
          </h1>
          <p className="text-slate-500 text-sm">{classroom.subject}</p>
        </div>
        <div className="flex items-center gap-3">
          <div className="text-center px-4 py-2 rounded-xl bg-primary-50 dark:bg-primary-900/20">
            <p className="text-xs text-slate-400">Join Code</p>
            <p className="text-lg font-black text-primary-700 dark:text-primary-400 font-mono">
              {classroom.joinCode}
            </p>
          </div>
        </div>
      </div>

      {/* Tabs */}
      <div className="flex gap-1 bg-slate-100 dark:bg-slate-800 p-1 rounded-xl">
        {tabs.map((tab) => (
          <button
            key={tab.key}
            onClick={() => setActiveTab(tab.key)}
            className={clsx(
              "flex-1 py-2.5 px-4 rounded-lg text-sm font-semibold transition-all",
              activeTab === tab.key
                ? "bg-white dark:bg-slate-700 text-slate-900 dark:text-white shadow-sm"
                : "text-slate-500 hover:text-slate-700 dark:hover:text-slate-300",
            )}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {/* Students Tab */}
      {activeTab === "students" && (
        <div className="table-wrapper">
          {classroom.students?.length === 0 ? (
            <p className="text-center text-slate-400 py-8">
              No students have joined yet.
            </p>
          ) : (
            <table className="table">
              <thead>
                <tr>
                  <th>Student</th>
                  <th>Email</th>
                  <th>Joined</th>
                </tr>
              </thead>
              <tbody>
                {classroom.students?.map((s) => (
                  <tr key={s.id}>
                    <td>
                      <div className="flex items-center gap-3">
                        <div className="w-8 h-8 rounded-full bg-gradient-to-br from-primary-700 to-accent-500 flex items-center justify-center text-white font-bold text-xs">
                          {s.name?.[0] ?? "?"}
                        </div>
                        <span className="font-semibold text-slate-800 dark:text-slate-100">
                          {s.name}
                        </span>
                      </div>
                    </td>
                    <td className="text-slate-500 text-sm">{s.email}</td>
                    <td className="text-slate-400 text-xs">
                      {new Date(s.joinedAt).toLocaleDateString()}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}

      {/* Tests Tab */}
      {activeTab === "tests" && (
        <div className="space-y-4">
          <button
            onClick={() => setShowAssignForm(!showAssignForm)}
            className="btn-primary"
          >
            {showAssignForm ? "✕ Cancel" : "+ Assign Test"}
          </button>

          {showAssignForm && (
            <div className="card p-5">
              <form onSubmit={handleAssignTest} className="space-y-4 max-w-md">
                <div>
                  <label className="label">Select Quiz</label>
                  <select
                    value={assignForm.quizId}
                    onChange={(e) =>
                      setAssignForm({ ...assignForm, quizId: e.target.value })
                    }
                    required
                    className="input"
                  >
                    <option value="">-- Choose a quiz --</option>
                    {quizzes.map((q) => (
                      <option key={q.id} value={q.id}>
                        {q.title}
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="label">Due Date</label>
                  <input
                    type="datetime-local"
                    value={assignForm.dueDate}
                    onChange={(e) =>
                      setAssignForm({ ...assignForm, dueDate: e.target.value })
                    }
                    required
                    className="input"
                  />
                </div>
                <button type="submit" className="btn-primary">
                  Assign Test
                </button>
              </form>
            </div>
          )}

          {tests.length === 0 ? (
            <p className="text-center text-slate-400 py-8">
              No tests assigned yet.
            </p>
          ) : (
            <div className="space-y-3">
              {tests.map((t) => (
                <div key={t.id} className="card p-5">
                  <div className="flex items-start justify-between gap-4">
                    <div>
                      <h4 className="font-bold text-slate-900 dark:text-white">
                        {t.quizTitle}
                      </h4>
                      <p className="text-xs text-slate-400 mt-1">
                        Due: {new Date(t.dueDate).toLocaleString()}
                      </p>
                    </div>
                    <div className="flex items-center gap-3 text-sm">
                      <span className="text-emerald-600 font-semibold">
                        {t.submittedCount}/{t.totalStudents} submitted
                      </span>
                      <button
                        onClick={() => navigate(`/teacher/tests/${t.id}`)}
                        className="btn-secondary py-1.5 px-3 text-xs"
                      >
                        View Submissions
                      </button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Leaderboard Tab */}
      {activeTab === "leaderboard" && (
        <div className="table-wrapper">
          {leaderboard.length === 0 ? (
            <p className="text-center text-slate-400 py-8">No data yet.</p>
          ) : (
            <table className="table">
              <thead>
                <tr>
                  <th>Rank</th>
                  <th>Student</th>
                  <th>Avg Score</th>
                </tr>
              </thead>
              <tbody>
                {leaderboard.map((entry, idx) => (
                  <tr key={entry.userId}>
                    <td>
                      <span
                        className={clsx(
                          "font-black text-lg",
                          idx === 0
                            ? "text-amber-500"
                            : idx === 1
                              ? "text-slate-500"
                              : idx === 2
                                ? "text-orange-500"
                                : "text-slate-400",
                        )}
                      >
                        #{idx + 1}
                      </span>
                    </td>
                    <td>
                      <div className="flex items-center gap-3">
                        <div className="w-8 h-8 rounded-full bg-gradient-to-br from-primary-700 to-accent-500 flex items-center justify-center text-white font-bold text-xs">
                          {entry.name?.[0] ?? "?"}
                        </div>
                        <span className="font-semibold text-slate-800 dark:text-slate-100">
                          {entry.name}
                        </span>
                      </div>
                    </td>
                    <td>
                      <span className="font-black text-primary-600">
                        {Math.round(entry.score)}%
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}
    </div>
  );
}
