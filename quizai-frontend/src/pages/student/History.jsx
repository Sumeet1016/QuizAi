export { History as default } from './StudentPages.jsx';
export function History() {
  const [attempts, setAttempts] = useState([]);
  const [totalPages, setTotal]  = useState(0);
  const [loading, setLoading]   = useState(true);
  const { page, goToPage }      = usePagination();

  useEffect(() => {
    setLoading(true);
    attemptApi.getHistory({ page, size: 10 })
      .then(r => { setAttempts(r.data.data.content); setTotal(r.data.data.totalPages); })
      .catch(() => {})
      .finally(() => setLoading(false));
  }, [page]);

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-black text-slate-900 dark:text-white">Attempt History 📊</h1>
      {loading ? <PageLoader /> : attempts.length === 0 ? (
        <EmptyState emoji="📝" title="No attempts yet" description="Take your first quiz to build your history" action={<Link to="/quizzes" className="btn-primary inline-flex">Browse Quizzes</Link>} />
      ) : (
        <>
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>Quiz</th><th>Subject</th><th>Score</th><th>Status</th><th>Date</th><th></th>
                </tr>
              </thead>
              <tbody>
                {attempts.map(a => {
                  const subj = SUBJECTS.find(s => s.name === a.subjectName);
                  return (
                    <tr key={a.attemptId}>
                      <td className="font-medium text-slate-800 dark:text-slate-100">{a.quizTitle}</td>
                      <td>
                        <span className="flex items-center gap-1.5">
                          <span>{subj?.icon ?? '📝'}</span>{a.subjectName}
                        </span>
                      </td>
                      <td>
                        <span className={clsx('font-black', a.percentage >= 70 ? 'text-emerald-600' : a.percentage >= 50 ? 'text-amber-500' : 'text-red-500')}>
                          {round(a.percentage)}%
                        </span>
                      </td>
                      <td><StatusBadge status={a.status} /></td>
                      <td className="text-slate-400 text-xs">{timeAgo(a.submittedAt)}</td>
                      <td>
                        <div className="flex gap-2">
                          <Link to={`/result/${a.attemptId}`} className="text-xs text-primary-600 hover:underline font-semibold">Review</Link>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
          <Pagination page={page} totalPages={totalPages} onPageChange={goToPage} />
        </>
      )}
    </div>
  );
}
