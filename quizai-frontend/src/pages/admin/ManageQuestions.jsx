import { useState, useEffect } from "react";
import { usePagination } from "../../hooks";
import Pagination from "../../components/ui/Pagination.jsx";
import PageLoader from "../../components/ui/PageLoader.jsx";
import ConfirmDialog from "../../components/ui/ConfirmDialog.jsx";
import { questionApi, subjectsApi } from "../../api/index.js";
import clsx from "clsx";

export default function ManageQuestions() {
  const [questions, setQuestions] = useState([]);
  const [totalPages, setTotal] = useState(0);
  const [loading, setLoading] = useState(true);
  const [deleteId, setDeleteId] = useState(null);
  const [showAddModal, setShowAddModal] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [subjects, setSubjects] = useState([]);
  const [chapters, setChapters] = useState([]);
  const [loadingChapters, setLoadingChapters] = useState(false);
  const [notification, setNotification] = useState({
    show: false,
    message: "",
    type: "",
  });
  const { page, goToPage } = usePagination();

  const [formData, setFormData] = useState({
    content: "",
    questionType: "MCQ",
    difficulty: "MEDIUM",
    explanation: "",
    topicTag: "",
    subjectId: "",
    chapterId: "",
    options: [
      { optionText: "", optionLabel: "A", isCorrect: false },
      { optionText: "", optionLabel: "B", isCorrect: false },
      { optionText: "", optionLabel: "C", isCorrect: false },
      { optionText: "", optionLabel: "D", isCorrect: false },
    ],
  });

  const showNotification = (message, type = "success") => {
    setNotification({ show: true, message, type });
    setTimeout(
      () => setNotification({ show: false, message: "", type: "" }),
      3000,
    );
  };

  // Fetch subjects on component mount
  useEffect(() => {
    fetchSubjects();
  }, []);

  const fetchSubjects = async () => {
    try {
      const response = await subjectsApi.getAll();
      setSubjects(response.data.data);
    } catch (error) {
      console.error("Failed to fetch subjects", error);
      showNotification("Failed to load subjects", "error");
    }
  };

  const fetchChaptersBySubject = async (subjectId) => {
    if (!subjectId) {
      setChapters([]);
      return;
    }

    setLoadingChapters(true);
    try {
      const response = await subjectsApi.getChapters(subjectId);
      setChapters(response.data.data);
    } catch (error) {
      console.error("Failed to fetch chapters", error);
      setChapters([]);
      showNotification("Failed to load chapters", "error");
    } finally {
      setLoadingChapters(false);
    }
  };

  const fetchQuestions = () => {
    setLoading(true);
    questionApi
      .getAll({ page, size: 20 })
      .then((r) => {
        setQuestions(r.data.data.content);
        setTotal(r.data.data.totalPages);
      })
      .catch(() => {
        showNotification("Failed to load questions", "error");
      })
      .finally(() => setLoading(false));
  };

  useEffect(fetchQuestions, [page]);

  const handleDelete = async () => {
    if (!deleteId) return;
    try {
      await questionApi.delete(deleteId);
      showNotification("Question deleted successfully", "success");
      fetchQuestions();
    } catch {
      showNotification("Delete failed", "error");
    } finally {
      setDeleteId(null);
    }
  };

  const handleSubjectChange = (subjectId) => {
    setFormData({ ...formData, subjectId, chapterId: "" });
    fetchChaptersBySubject(subjectId);
  };

  const handleAddQuestion = async () => {
    // Validation
    if (!formData.content.trim()) {
      showNotification("Please enter question text", "error");
      return;
    }

    if (!formData.chapterId) {
      showNotification("Please select a chapter", "error");
      return;
    }

    if (!formData.topicTag.trim()) {
      showNotification("Please enter a topic tag", "error");
      return;
    }

    const hasCorrect = formData.options.some((opt) => opt.isCorrect);
    if (!hasCorrect) {
      showNotification("Please mark at least one option as correct", "error");
      return;
    }

    const allOptionsFilled = formData.options.every((opt) =>
      opt.optionText.trim(),
    );
    if (!allOptionsFilled) {
      showNotification("Please fill all option texts", "error");
      return;
    }

    setSubmitting(true);
    try {
      const payload = {
        content: formData.content,
        questionType: formData.questionType,
        difficulty: formData.difficulty,
        explanation: formData.explanation || "",
        topicTag: formData.topicTag,
        chapterId: parseInt(formData.chapterId),
        options: formData.options.map((opt) => ({
          optionText: opt.optionText,
          optionLabel: opt.optionLabel,
          isCorrect: opt.isCorrect,
        })),
      };

      console.log("Sending payload:", payload);
      await questionApi.create(payload);
      showNotification("Question added successfully!", "success");
      setShowAddModal(false);
      resetForm();
      fetchQuestions();
    } catch (error) {
      console.error("Error:", error.response?.data);
      const errorMessage =
        error.response?.data?.message || "Failed to add question";
      showNotification(errorMessage, "error");
    } finally {
      setSubmitting(false);
    }
  };

  const resetForm = () => {
    setFormData({
      content: "",
      questionType: "MCQ",
      difficulty: "MEDIUM",
      explanation: "",
      topicTag: "",
      subjectId: "",
      chapterId: "",
      options: [
        { optionText: "", optionLabel: "A", isCorrect: false },
        { optionText: "", optionLabel: "B", isCorrect: false },
        { optionText: "", optionLabel: "C", isCorrect: false },
        { optionText: "", optionLabel: "D", isCorrect: false },
      ],
    });
    setChapters([]);
  };

  const handleOptionChange = (index, field, value) => {
    const newOptions = [...formData.options];
    if (field === "isCorrect") {
      // Only one correct answer
      newOptions.forEach((opt, i) => {
        opt.isCorrect = i === index;
      });
    } else {
      newOptions[index][field] = value;
    }
    setFormData({ ...formData, options: newOptions });
  };

  return (
    <div className="space-y-5">
      {/* Notification Bar */}
      {notification.show && (
        <div
          className={`fixed top-4 right-4 z-50 px-4 py-2 rounded-lg shadow-lg ${
            notification.type === "success"
              ? "bg-green-500 text-white"
              : "bg-red-500 text-white"
          }`}
        >
          {notification.message}
        </div>
      )}

      <div className="page-header flex justify-between items-center">
        <h1 className="text-2xl font-black text-slate-900 dark:text-white">
          Question Bank ❓
        </h1>
        <button
          onClick={() => setShowAddModal(true)}
          className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg font-medium transition"
        >
          + Add Question
        </button>
      </div>

      {loading ? (
        <PageLoader />
      ) : (
        <>
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>Question</th>
                  <th>Type</th>
                  <th>Difficulty</th>
                  <th>Chapter</th>
                  <th>Source</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {questions.map((q) => (
                  <tr key={q.id}>
                    <td className="max-w-sm">
                      <p className="text-sm font-medium text-slate-800 dark:text-slate-100 truncate max-w-xs">
                        {q.content}
                      </p>
                    </td>
                    <td>
                      <span className="badge bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300 text-xs">
                        {q.questionType}
                      </span>
                    </td>
                    <td>
                      <span
                        className={clsx(
                          "badge text-xs",
                          q.difficulty === "EASY"
                            ? "badge-easy"
                            : q.difficulty === "MEDIUM"
                              ? "badge-medium"
                              : "badge-hard",
                        )}
                      >
                        {q.difficulty}
                      </span>
                    </td>
                    <td className="text-xs text-slate-400">
                      {q.chapterName ?? "—"}
                    </td>
                    <td>
                      <span
                        className={clsx(
                          "badge text-xs",
                          q.aiGenerated
                            ? "bg-purple-100 text-purple-700"
                            : "bg-blue-100 text-blue-700",
                        )}
                      >
                        {q.aiGenerated ? "AI" : "Manual"}
                      </span>
                    </td>
                    <td>
                      <button
                        onClick={() => setDeleteId(q.id)}
                        className="text-xs text-red-500 hover:text-red-700 font-semibold"
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination
            page={page}
            totalPages={totalPages}
            onPageChange={goToPage}
          />
        </>
      )}

      <ConfirmDialog
        open={!!deleteId}
        title="Delete Question"
        message="Are you sure? This cannot be undone."
        confirmLabel="Delete"
        danger
        onConfirm={handleDelete}
        onCancel={() => setDeleteId(null)}
      />

      {/* Add Question Modal */}
      {showAddModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
          <div className="bg-white dark:bg-slate-800 rounded-xl max-w-3xl w-full max-h-[90vh] overflow-y-auto">
            <div className="p-6 border-b border-slate-200 dark:border-slate-700 flex justify-between items-center sticky top-0 bg-white dark:bg-slate-800">
              <h2 className="text-xl font-bold">Add New Question</h2>
              <button
                onClick={() => setShowAddModal(false)}
                className="text-slate-500 hover:text-slate-700 text-2xl"
              >
                ×
              </button>
            </div>

            <div className="p-6 space-y-4">
              {/* Question Text */}
              <div>
                <label className="block text-sm font-medium mb-1">
                  Question *
                </label>
                <textarea
                  value={formData.content}
                  onChange={(e) =>
                    setFormData({ ...formData, content: e.target.value })
                  }
                  className="w-full border rounded-lg p-2 dark:bg-slate-700 dark:border-slate-600"
                  rows="3"
                  placeholder="Enter your question here..."
                />
              </div>

              {/* Subject Selection */}
              <div>
                <label className="block text-sm font-medium mb-1">
                  Subject *
                </label>
                <select
                  value={formData.subjectId}
                  onChange={(e) => handleSubjectChange(e.target.value)}
                  className="w-full border rounded-lg p-2 dark:bg-slate-700"
                >
                  <option value="">Select Subject</option>
                  {subjects.map((subject) => (
                    <option key={subject.id} value={subject.id}>
                      {subject.name} ({subject.questionCount} questions)
                    </option>
                  ))}
                </select>
              </div>

              {/* Chapter Selection */}
              <div>
                <label className="block text-sm font-medium mb-1">
                  Chapter *
                </label>
                <select
                  value={formData.chapterId}
                  onChange={(e) =>
                    setFormData({ ...formData, chapterId: e.target.value })
                  }
                  className="w-full border rounded-lg p-2 dark:bg-slate-700"
                  disabled={!formData.subjectId || loadingChapters}
                >
                  <option value="">Select Chapter</option>
                  {chapters.map((chapter) => (
                    <option key={chapter.id} value={chapter.id}>
                      {chapter.name} ({chapter.questionCount} questions)
                    </option>
                  ))}
                </select>
                {loadingChapters && (
                  <p className="text-sm text-gray-500 mt-1">
                    Loading chapters...
                  </p>
                )}
              </div>

              {/* Type and Difficulty */}
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium mb-1">
                    Type *
                  </label>
                  <select
                    value={formData.questionType}
                    onChange={(e) =>
                      setFormData({ ...formData, questionType: e.target.value })
                    }
                    className="w-full border rounded-lg p-2 dark:bg-slate-700"
                  >
                    <option value="MCQ">Multiple Choice</option>
                    <option value="TRUE_FALSE">True/False</option>
                    <option value="FILL_BLANK">Fill in the Blank</option>
                    <option value="ASSERTION_REASON">Assertion & Reason</option>
                  </select>
                </div>

                <div>
                  <label className="block text-sm font-medium mb-1">
                    Difficulty *
                  </label>
                  <select
                    value={formData.difficulty}
                    onChange={(e) =>
                      setFormData({ ...formData, difficulty: e.target.value })
                    }
                    className="w-full border rounded-lg p-2 dark:bg-slate-700"
                  >
                    <option value="EASY">Easy</option>
                    <option value="MEDIUM">Medium</option>
                    <option value="HARD">Hard</option>
                  </select>
                </div>
              </div>

              {/* Topic Tag */}
              <div>
                <label className="block text-sm font-medium mb-1">
                  Topic Tag *
                </label>
                <input
                  value={formData.topicTag}
                  onChange={(e) =>
                    setFormData({ ...formData, topicTag: e.target.value })
                  }
                  className="w-full border rounded-lg p-2 dark:bg-slate-700"
                  placeholder="e.g., Newton's Laws, Photosynthesis, Chemical Bonding"
                />
              </div>

              {/* Explanation */}
              <div>
                <label className="block text-sm font-medium mb-1">
                  Explanation (Optional)
                </label>
                <textarea
                  value={formData.explanation}
                  onChange={(e) =>
                    setFormData({ ...formData, explanation: e.target.value })
                  }
                  className="w-full border rounded-lg p-2 dark:bg-slate-700"
                  rows="2"
                  placeholder="Explain why the answer is correct..."
                />
              </div>

              {/* Options */}
              <div>
                <label className="block text-sm font-medium mb-2">
                  Options *
                </label>
                <div className="space-y-2">
                  {formData.options.map((opt, idx) => (
                    <div key={idx} className="flex gap-2 items-center">
                      <div className="w-12 font-semibold text-center">
                        {opt.optionLabel}
                      </div>
                      <input
                        type="text"
                        value={opt.optionText}
                        onChange={(e) =>
                          handleOptionChange(idx, "optionText", e.target.value)
                        }
                        className="flex-1 border rounded-lg p-2 dark:bg-slate-700"
                        placeholder={`Option ${opt.optionLabel} text`}
                      />
                      <label className="flex items-center gap-1 whitespace-nowrap">
                        <input
                          type="radio"
                          name="correctOption"
                          checked={opt.isCorrect}
                          onChange={() =>
                            handleOptionChange(idx, "isCorrect", true)
                          }
                        />
                        <span className="text-sm">Correct</span>
                      </label>
                    </div>
                  ))}
                </div>
              </div>
            </div>

            <div className="p-6 border-t border-slate-200 dark:border-slate-700 flex justify-end gap-3">
              <button
                onClick={() => setShowAddModal(false)}
                className="px-4 py-2 border rounded-lg hover:bg-slate-50 dark:hover:bg-slate-700"
              >
                Cancel
              </button>
              <button
                onClick={handleAddQuestion}
                disabled={submitting}
                className="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 disabled:opacity-50"
              >
                {submitting ? "Adding..." : "Add Question"}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
