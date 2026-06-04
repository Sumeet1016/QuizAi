import { useState, useEffect } from "react";
import { adminApi,quizApi } from "../../api/index.js";

import {PageLoader} from "../../components/ui";
import { EmptyState } from "../../components/ui";
import { Pagination } from "../../components/ui";
import { usePagination } from "../../hooks/index.js";

import clsx from "clsx";

import toast from "react-hot-toast";

export default function ManageQuizzes() {
  const [quizzes, setQuizzes] = useState([]);
  const [totalPages, setTotal] = useState(0);
  const [loading, setLoading] = useState(true);
  const { page, goToPage } = usePagination();

  const fetchQuizzes = () => {
    setLoading(true);
    quizApi
      .getAll({ page, size: 15 })
      .then((r) => {
        setQuizzes(r.data.data.content);
        setTotal(r.data.data.totalPages);
      })
      .catch(() => {})
      .finally(() => setLoading(false));
  };

  useEffect(fetchQuizzes, [page]);

  const togglePublish = async (id) => {
    await quizApi.togglePublish(id);
    fetchQuizzes();
    toast.success("Publish status updated");
  };

  return (
    <div className="space-y-5">
      <div className="page-header">
        <h1 className="text-2xl font-black text-slate-900 dark:text-white">
          Manage Quizzes 📝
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
                  <th>Title</th>
                  <th>Type</th>
                  <th>Questions</th>
                  <th>Duration</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {quizzes.map((q) => (
                  <tr key={q.id}>
                    <td className="font-semibold text-slate-800 dark:text-slate-100">
                      {q.title}
                    </td>
                    <td>
                      <span className="badge bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300 text-xs">
                        {q.quizType}
                      </span>
                    </td>
                    <td className="text-slate-600 dark:text-slate-300">
                      {q.totalQuestions}
                    </td>
                    <td className="text-slate-500">{q.durationMinutes}m</td>
                    <td>
                      <span
                        className={clsx(
                          "badge text-xs",
                          q.published
                            ? "bg-emerald-100 text-emerald-700"
                            : "bg-amber-100 text-amber-700",
                        )}
                      >
                        {q.published ? "Published" : "Draft"}
                      </span>
                    </td>
                    <td>
                      <button
                        onClick={() => togglePublish(q.id)}
                        className="text-xs font-semibold text-primary-600 hover:text-primary-800 dark:hover:text-primary-400"
                      >
                        {q.published ? "Unpublish" : "Publish"}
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
    </div>
  );
}
