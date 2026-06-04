import { useState,useEffect} from "react";
import { usePagination } from "../../hooks";
import  Pagination  from "../../components/ui/Pagination.jsx";
import PageLoader from "../../components/ui/PageLoader.jsx";
import  ConfirmDialog  from "../../components/ui/ConfirmDialog.jsx";

import { questionApi } from "../../api/index.js";

export default function ManageQuestions() {
  const [questions, setQuestions] = useState([]);
  const [totalPages, setTotal] = useState(0);
  const [loading, setLoading] = useState(true);
  const [deleteId, setDeleteId] = useState(null);
  const { page, goToPage } = usePagination();

  const fetchQuestions = () => {
    setLoading(true);
    questionApi
      .getAll({ page, size: 20 })
      .then((r) => {
        setQuestions(r.data.data.content);
        setTotal(r.data.data.totalPages);
      })
      .catch(() => {})
      .finally(() => setLoading(false));
  };

  useEffect(fetchQuestions, [page]);

  const handleDelete = async () => {
    if (!deleteId) return;
    try {
      await questionApi.delete(deleteId);
      toast.success("Question deleted");
      fetchQuestions();
    } catch {
      toast.error("Delete failed");
    } finally {
      setDeleteId(null);
    }
  };

  return (
    <div className="space-y-5">
      <div className="page-header">
        <h1 className="text-2xl font-black text-slate-900 dark:text-white">
          Question Bank ❓
        </h1>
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
                        {q.questionType?.replace("_", " ")}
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
    </div>
  );
}
