import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { teacherApi, quizApi } from "../../api/index.js";
import { PageLoader } from "../../components/ui/index.jsx";
import toast from "react-hot-toast";

export default function CreateQuiz() {
  const navigate = useNavigate();
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [form, setForm] = useState({
    title: "",
    quizType: "PRACTICE",
    durationMinutes: 30,
    negativeMarking: 1,
    subjectId: "",
    chapterId: "",
    questionIds: [],
  });

  useEffect(() => {
    teacherApi
      .getMyQuestions()
      .then((r) => setQuestions(r.data.data ?? r.data ?? []))
      .catch(() => toast.error("Failed to load questions"))
      .finally(() => setLoading(false));
  }, []);

  const toggleQuestion = (questionId) => {
    setForm((prev) => ({
      ...prev,
      questionIds: prev.questionIds.includes(questionId)
        ? prev.questionIds.filter((id) => id !== questionId)
        : [...prev.questionIds, questionId],
    }));
  };

 const handleSubmit = async (e) => {
   e.preventDefault();

   if (form.questionIds.length === 0) {
     toast.error("Please select at least one question");
     return;
   }

   if (!form.title.trim()) {
     toast.error("Please enter a quiz title");
     return;
   }

   setSubmitting(true);
   try {
     const payload = {
       title: form.title.trim(),
       quizType: form.quizType,
       durationMinutes: parseInt(form.durationMinutes) || 60,
       negativeMarking: parseFloat(form.negativeMarking) || 1.0,
       subjectId: form.subjectId ? parseInt(form.subjectId) : null,
       chapterId: form.chapterId ? parseInt(form.chapterId) : null,
       questionIds: form.questionIds.map((id) =>
         typeof id === "number" ? id : parseInt(id),
       ),
       isPublished: true,
     };

     console.log(
       "Creating quiz with payload:",
       JSON.stringify(payload, null, 2),
     );

     const response = await quizApi.create(payload);
     console.log("Quiz created:", response.data);

     toast.success("Quiz created and published!");
     navigate("/teacher/tests");
   } catch (err) {
     console.error("Quiz creation error:", err);
     console.error("Response:", err.response?.data);

     const errorData = err.response?.data?.data;
     if (errorData) {
       const messages = Object.entries(errorData)
         .map(([field, msg]) => `${field}: ${msg}`)
         .join(", ");
       toast.error(messages);
     } else {
       toast.error(err.response?.data?.message || "Failed to create quiz");
     }
   } finally {
     setSubmitting(false);
   }
 };

  if (loading) return <PageLoader />;

  const selectedCount = form.questionIds.length;
  const totalMarks = selectedCount * 4;

  return (
    <div className="space-y-5">
      <div className="page-header">
        <h1 className="text-2xl font-black text-slate-900 dark:text-white">
          Create Quiz
        </h1>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Form */}
        <div className="lg:col-span-1">
          <div className="card p-5 space-y-4">
            <h3 className="font-bold text-slate-900 dark:text-white">
              Quiz Details
            </h3>

            <div>
              <label className="label">Quiz Title</label>
              <input
                value={form.title}
                onChange={(e) => setForm({ ...form, title: e.target.value })}
                required
                placeholder="e.g., Physics Test 1"
                className="input"
              />
            </div>

            <div>
              <label className="label">Quiz Type</label>
              <select
                value={form.quizType}
                onChange={(e) => setForm({ ...form, quizType: e.target.value })}
                className="input"
              >
                <option value="PRACTICE">Practice</option>
                <option value="MOCK">Mock Test</option>
                <option value="CHAPTER">Chapter Test</option>
              </select>
            </div>

            <div>
              <label className="label">Duration (minutes)</label>
              <input
                type="number"
                value={form.durationMinutes}
                onChange={(e) =>
                  setForm({
                    ...form,
                    durationMinutes: parseInt(e.target.value),
                  })
                }
                required
                className="input"
              />
            </div>

            <div>
              <label className="label">Negative Marking</label>
              <input
                type="number"
                step="0.5"
                value={form.negativeMarking}
                onChange={(e) =>
                  setForm({
                    ...form,
                    negativeMarking: parseFloat(e.target.value),
                  })
                }
                className="input"
              />
            </div>

            <div className="bg-slate-50 dark:bg-slate-800 p-3 rounded-lg text-sm space-y-1">
              <p className="text-slate-500">
                Selected:{" "}
                <span className="font-bold text-primary-600">
                  {selectedCount}
                </span>{" "}
                questions
              </p>
              <p className="text-slate-500">
                Total Marks:{" "}
                <span className="font-bold text-primary-600">{totalMarks}</span>
              </p>
            </div>

            <button
              onClick={handleSubmit}
              disabled={submitting || form.questionIds.length === 0}
              className="btn-primary w-full justify-center py-3"
            >
              {submitting
                ? "Creating..."
                : `✓ Create & Publish Quiz (${selectedCount} Q)`}
            </button>
          </div>
        </div>

        {/* Question Selection */}
        <div className="lg:col-span-2">
          <div className="card p-5">
            <h3 className="font-bold text-slate-900 dark:text-white mb-4">
              Select Questions ({selectedCount} selected)
            </h3>

            {questions.length === 0 ? (
              <div className="text-center py-8">
                <p className="text-slate-400 mb-3">No questions available</p>
                <button
                  onClick={() => navigate("/teacher/questions")}
                  className="btn-primary"
                >
                  + Add Questions First
                </button>
              </div>
            ) : (
              <div className="space-y-2 max-h-96 overflow-y-auto">
                {questions.map((q) => {
                  const isSelected = form.questionIds.includes(q.id);
                  return (
                    <button
                      key={q.id}
                      onClick={() => toggleQuestion(q.id)}
                      className={`w-full text-left p-3 rounded-lg border-2 transition-all ${
                        isSelected
                          ? "border-primary-500 bg-primary-50 dark:bg-primary-900/20"
                          : "border-slate-200 dark:border-slate-700 hover:border-primary-300"
                      }`}
                    >
                      <div className="flex items-start gap-3">
                        <div
                          className={`w-5 h-5 rounded border-2 flex items-center justify-center shrink-0 mt-0.5 ${
                            isSelected
                              ? "bg-primary-600 border-primary-600"
                              : "border-slate-300"
                          }`}
                        >
                          {isSelected && (
                            <span className="text-white text-xs">✓</span>
                          )}
                        </div>
                        <div className="flex-1 min-w-0">
                          <p className="text-sm text-slate-800 dark:text-slate-200 truncate">
                            {q.content}
                          </p>
                          <div className="flex items-center gap-2 mt-1">
                            <span className="badge bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300 text-xs">
                              {q.difficulty}
                            </span>
                            <span className="badge bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300 text-xs">
                              {q.topicTag}
                            </span>
                          </div>
                        </div>
                      </div>
                    </button>
                  );
                })}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
