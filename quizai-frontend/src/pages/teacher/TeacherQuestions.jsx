import { useEffect, useState } from "react";
import { teacherApi, quizApi } from "../../api/index.js";
import {
  PageLoader,
  EmptyState,
  DifficultyBadge,
} from "../../components/ui/index.jsx";
import toast from "react-hot-toast";

export default function TeacherQuestions() {
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [form, setForm] = useState({
    content: "",
    questionType: "MCQ",
    difficulty: "EASY",
    explanation: "",
    topicTag: "",
    chapterId: "",
    options: [
      { optionText: "", isCorrect: false, optionLabel: "A" },
      { optionText: "", isCorrect: false, optionLabel: "B" },
      { optionText: "", isCorrect: false, optionLabel: "C" },
      { optionText: "", isCorrect: false, optionLabel: "D" },
    ],
  });

  const fetchQuestions = () => {
    setLoading(true);
    teacherApi
      .getMyQuestions()
      .then((r) => setQuestions(r.data.data ?? r.data ?? []))
      .catch(() => toast.error("Failed to load questions"))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchQuestions();
  }, []);

  const handleOptionChange = (index, field, value) => {
    const newOptions = [...form.options];
    newOptions[index][field] = value;
    setForm({ ...form, options: newOptions });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await quizApi.create({
        ...form,
        options: form.options.filter((o) => o.optionText.trim() !== ""),
        chapterId: form.chapterId ? parseInt(form.chapterId) : null,
      });
      toast.success("Question created!");
      setShowForm(false);
      setForm({
        content: "",
        questionType: "MCQ",
        difficulty: "EASY",
        explanation: "",
        topicTag: "",
        chapterId: "",
        options: [
          { optionText: "", isCorrect: false, optionLabel: "A" },
          { optionText: "", isCorrect: false, optionLabel: "B" },
          { optionText: "", isCorrect: false, optionLabel: "C" },
          { optionText: "", isCorrect: false, optionLabel: "D" },
        ],
      });
      fetchQuestions();
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to create question");
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <PageLoader />;

  return (
    <div className="space-y-5">
      <div className="page-header">
        <h1 className="text-2xl font-black text-slate-900 dark:text-white">
          My Questions
        </h1>
        <button onClick={() => setShowForm(!showForm)} className="btn-primary">
          {showForm ? "✕ Cancel" : "+ Add Question"}
        </button>
      </div>

      {/* Create Form */}
      {showForm && (
        <div className="card p-6">
          <form onSubmit={handleSubmit} className="space-y-4 max-w-2xl">
            <div>
              <label className="label">Question Content</label>
              <textarea
                value={form.content}
                onChange={(e) => setForm({ ...form, content: e.target.value })}
                required
                placeholder="Enter the question"
                className="input"
                rows={3}
              />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="label">Question Type</label>
                <select
                  value={form.questionType}
                  onChange={(e) =>
                    setForm({ ...form, questionType: e.target.value })
                  }
                  className="input"
                >
                  <option value="MCQ">MCQ</option>
                  <option value="TRUE_FALSE">True/False</option>
                </select>
              </div>
              <div>
                <label className="label">Difficulty</label>
                <select
                  value={form.difficulty}
                  onChange={(e) =>
                    setForm({ ...form, difficulty: e.target.value })
                  }
                  className="input"
                >
                  <option value="EASY">Easy</option>
                  <option value="MEDIUM">Medium</option>
                  <option value="HARD">Hard</option>
                </select>
              </div>
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="label">Topic Tag</label>
                <input
                  value={form.topicTag}
                  onChange={(e) =>
                    setForm({ ...form, topicTag: e.target.value })
                  }
                  required
                  placeholder="e.g., algebra"
                  className="input"
                />
              </div>
              <div>
                <label className="label">Chapter ID (optional)</label>
                <input
                  value={form.chapterId}
                  onChange={(e) =>
                    setForm({ ...form, chapterId: e.target.value })
                  }
                  placeholder="Chapter ID"
                  className="input"
                />
              </div>
            </div>
            <div>
              <label className="label">Explanation</label>
              <textarea
                value={form.explanation}
                onChange={(e) =>
                  setForm({ ...form, explanation: e.target.value })
                }
                placeholder="Explanation (optional)"
                className="input"
                rows={2}
              />
            </div>

            {/* Options */}
            <div>
              <label className="label">Options</label>
              <div className="space-y-2">
                {form.options.map((opt, idx) => (
                  <div key={idx} className="flex items-center gap-3">
                    <span className="text-sm font-bold w-6">
                      {opt.optionLabel}
                    </span>
                    <input
                      value={opt.optionText}
                      onChange={(e) =>
                        handleOptionChange(idx, "optionText", e.target.value)
                      }
                      placeholder={`Option ${opt.optionLabel}`}
                      className="input flex-1"
                    />
                    <label className="flex items-center gap-1 text-sm cursor-pointer">
                      <input
                        type="checkbox"
                        checked={opt.isCorrect}
                        onChange={(e) =>
                          handleOptionChange(idx, "isCorrect", e.target.checked)
                        }
                      />
                      Correct
                    </label>
                  </div>
                ))}
              </div>
            </div>

            <button type="submit" disabled={submitting} className="btn-primary">
              {submitting ? "Creating..." : "Create Question"}
            </button>
          </form>
        </div>
      )}

      {/* Questions List */}
      {questions.length === 0 ? (
        <EmptyState
          emoji="📝"
          title="No questions yet"
          description="Add your first question"
        />
      ) : (
        <div className="space-y-3">
          {questions.map((q) => (
            <div key={q.id} className="card p-5">
              <div className="flex items-start gap-3">
                <div className="flex-1">
                  <div className="flex items-center gap-2 mb-2">
                    <DifficultyBadge difficulty={q.difficulty} />
                    <span className="badge bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300 text-xs">
                      {q.questionType}
                    </span>
                    <span className="badge bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300 text-xs">
                      {q.topicTag}
                    </span>
                  </div>
                  <p className="text-sm font-medium text-slate-800 dark:text-slate-100">
                    {q.content}
                  </p>
                  {q.explanation && (
                    <p className="text-xs text-slate-400 mt-2">
                      💡 {q.explanation}
                    </p>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
