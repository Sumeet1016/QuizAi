import { useState } from "react";
import { useForm } from "react-hook-form";
import { useNavigate } from "react-router-dom";
import { aiApi } from "../../api/index.js";
import {
  Loader,
  DifficultyBadge,
  EmptyState,
} from "../../components/ui/index.jsx";
import { QUESTION_TYPES, DIFFICULTIES } from "../../utils/constants.js";
import toast from "react-hot-toast";
import clsx from "clsx";

export default function GenerateQuiz() {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [questions, setQuestions] = useState([]);
  const [revealed, setRevealed] = useState({});
  const [selected, setSelected] = useState({});
  const [charCount, setCharCount] = useState(0);
  const [saving, setSaving] = useState(false);

  const { register, handleSubmit, getValues } = useForm({
    defaultValues: {
      numberOfQuestions: 10,
      difficulty: "MEDIUM",
      questionType: "MCQ",
      content: "",
    },
  });

  // Preview questions (existing behaviour)
  const onSubmit = async (data) => {
    if (charCount < 50) {
      toast.error("Please paste at least 50 characters of study material.");
      return;
    }

    setLoading(true);
    setQuestions([]);
    setRevealed({});
    setSelected({});

    try {
      const res = await aiApi.preview(data);

      if (!res.data || res.data.status !== "success") {
        throw new Error(res.data?.message || "Invalid response from server");
      }

      const qs = res.data.data?.questions || [];
      if (qs.length === 0) {
        throw new Error("No questions generated");
      }

      setQuestions(qs);
      toast.success(`${qs.length} questions generated! 🎉`);
    } catch (err) {
      console.error(err);
      toast.error(
        err.response?.data?.message ||
          err.message ||
          "AI generation failed. Please try again.",
      );
    } finally {
      setLoading(false);
    }
  };

  // Save generated questions as a real quiz and redirect to take it
  const handleSaveAndTake = async () => {
    const formData = getValues();

    if (!questions.length) {
      toast.error("Generate questions first");
      return;
    }

    setSaving(true);
    try {
      const payload = {
        ...formData,
        saveAsQuiz: true,
        quizTitle: `AI Quiz - ${new Date().toLocaleString()}`,
      };
      const res = await aiApi.generate(payload);

      // Expect backend to return { savedQuiz: { id } }
      const savedQuiz = res.data.data?.savedQuiz;
      if (savedQuiz && savedQuiz.id) {
        toast.success("Quiz saved! Redirecting...");
        navigate(`/quiz/${savedQuiz.id}`);
      } else {
        toast.error("Quiz was not saved properly");
      }
    } catch (err) {
      console.error(err);
      toast.error("Failed to save quiz");
    } finally {
      setSaving(false);
    }
  };

  const pickOption = (qIdx, optIdx) => {
    setSelected((prev) => ({ ...prev, [qIdx]: optIdx }));
    setTimeout(() => {
      setRevealed((prev) => ({ ...prev, [qIdx]: true }));
    }, 300);
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="page-header">
        <h1 className="text-2xl font-black">✨ AI Quiz Generator</h1>
        <p className="text-sm text-slate-500">
          Paste notes → get MCQs instantly
        </p>
      </div>

      {/* Form */}
      <div className="card p-6">
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-5">
          <div className="grid grid-cols-3 gap-4">
            <div>
              <label className="label">Questions</label>
              <select
                {...register("numberOfQuestions", { valueAsNumber: true })}
                className="input"
              >
                {[5, 10, 15, 20].map((n) => (
                  <option key={n} value={n}>
                    {n}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="label">Difficulty</label>
              <select {...register("difficulty")} className="input">
                {DIFFICULTIES.map((d) => (
                  <option key={d} value={d}>
                    {d}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="label">Type</label>
              <select {...register("questionType")} className="input">
                {QUESTION_TYPES.map((t) => (
                  <option key={t.value} value={t.value}>
                    {t.label}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <textarea
            {...register("content", { required: true, minLength: 50 })}
            onChange={(e) => setCharCount(e.target.value.length)}
            className="input"
            rows={6}
            placeholder="Paste study material..."
          />

          <p className="text-xs">
            {charCount} characters {charCount < 50 && "(minimum 50 required)"}
          </p>

          <button type="submit" className="btn-primary" disabled={loading}>
            {loading ? <Loader size="sm" /> : "Generate"}
          </button>
        </form>
      </div>

      {/* Loading state */}
      {loading && (
        <div className="card p-10 text-center">
          <p>Generating questions...</p>
        </div>
      )}

      {/* Questions preview + Save button */}
      {questions.length > 0 && (
        <div className="space-y-4">
          <h3 className="font-bold">{questions.length} Questions Generated</h3>

          {questions.map((q, i) => {
            const userSel = selected[i];
            const isRevealed = revealed[i];

            return (
              <div key={i} className="card p-4">
                <p className="font-medium">
                  {i + 1}. {q.content}
                </p>

                <div className="grid grid-cols-2 gap-2 mt-3">
                  {q.options?.length > 0 ? (
                    q.options.map((opt, idx) => {
                      const isChosen = userSel === idx;
                      const isAnswer = isRevealed && opt.isCorrect;
                      const isWrong = isRevealed && isChosen && !opt.isCorrect;

                      return (
                        <button
                          key={idx}
                          onClick={() => !isRevealed && pickOption(i, idx)}
                          className={clsx(
                            "p-2 border rounded text-left",
                            isAnswer && "bg-green-200",
                            isWrong && "bg-red-200",
                            isChosen && !isRevealed && "bg-blue-100",
                          )}
                        >
                          <b>{opt.optionLabel}</b> {opt.optionText}
                        </button>
                      );
                    })
                  ) : (
                    <p>No options generated</p>
                  )}
                </div>

                {isRevealed && (
                  <p className="mt-2 text-sm text-yellow-700">
                    💡 {q.explanation}
                  </p>
                )}

                <div className="mt-2">
                  <DifficultyBadge difficulty={q.difficulty} />
                </div>
              </div>
            );
          })}

          {/* ✅ Save & Take Quiz button */}
          <div className="flex justify-end mt-4">
            <button
              onClick={handleSaveAndTake}
              className="btn-primary"
              disabled={saving}
            >
              {saving ? "Saving..." : "💾 Save & Take Quiz"}
            </button>
          </div>
        </div>
      )}

      {/* Empty state */}
      {!loading && questions.length === 0 && (
        <EmptyState
          title="No questions yet"
          description="Paste content and generate"
        />
      )}
    </div>
  );
}
