import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { teacherApi } from "../../api/index.js";
import { PageLoader, EmptyState } from "../../components/ui/index.jsx";
import toast from "react-hot-toast";

export default function ClassroomList() {
  const [classrooms, setClassrooms] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ name: "", description: "", subject: "" });
  const [submitting, setSubmitting] = useState(false);

  const fetchClassrooms = () => {
    setLoading(true);
    teacherApi
      .getClassrooms()
      .then((r) => setClassrooms(r.data.data ?? r.data ?? []))
      .catch(() => toast.error("Failed to load classrooms"))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchClassrooms();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await teacherApi.createClassroom(form);
      toast.success("Classroom created!");
      setShowForm(false);
      setForm({ name: "", description: "", subject: "" });
      fetchClassrooms();
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to create classroom");
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <PageLoader />;

  return (
    <div className="space-y-5">
      <div className="page-header">
        <h1 className="text-2xl font-black text-slate-900 dark:text-white">
          My Classrooms
        </h1>
        <button onClick={() => setShowForm(!showForm)} className="btn-primary">
          {showForm ? "✕ Cancel" : "+ New Classroom"}
        </button>
      </div>

      {/* Create Form */}
      {showForm && (
        <div className="card p-6">
          <form onSubmit={handleCreate} className="space-y-4 max-w-lg">
            <div>
              <label className="label">Classroom Name</label>
              <input
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                required
                placeholder="e.g., Physics Batch 2024"
                className="input"
              />
            </div>
            <div>
              <label className="label">Subject</label>
              <input
                value={form.subject}
                onChange={(e) => setForm({ ...form, subject: e.target.value })}
                required
                placeholder="e.g., Physics"
                className="input"
              />
            </div>
            <div>
              <label className="label">Description (optional)</label>
              <textarea
                value={form.description}
                onChange={(e) =>
                  setForm({ ...form, description: e.target.value })
                }
                placeholder="Brief description of the classroom"
                className="input"
                rows={3}
              />
            </div>
            <button type="submit" disabled={submitting} className="btn-primary">
              {submitting ? "Creating..." : "Create Classroom"}
            </button>
          </form>
        </div>
      )}

      {/* Classroom List */}
      {classrooms.length === 0 ? (
        <EmptyState
          emoji="🏫"
          title="No classrooms yet"
          description="Create your first classroom to get started"
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {classrooms.map((c) => (
            <Link
              key={c.id}
              to={`/teacher/classrooms/${c.id}`}
              className="card p-5 hover:shadow-md hover:-translate-y-0.5 transition-all block"
            >
              <div className="flex items-start justify-between mb-3">
                <div className="flex items-center gap-3">
                  <div className="w-10 h-10 rounded-xl bg-primary-100 dark:bg-primary-900/30 flex items-center justify-center text-xl">
                    🏫
                  </div>
                  <div>
                    <h3 className="font-bold text-slate-900 dark:text-white">
                      {c.name}
                    </h3>
                    <p className="text-xs text-slate-400">{c.subject}</p>
                  </div>
                </div>
                <span className="badge bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300 text-xs">
                  {c.studentCount ?? 0} students
                </span>
              </div>
              <div className="flex items-center gap-3 text-xs text-slate-400">
                <span>
                  Code:{" "}
                  <strong className="text-primary-600 font-mono">
                    {c.joinCode}
                  </strong>
                </span>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
