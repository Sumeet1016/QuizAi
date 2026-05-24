export { QuizList as default } from './StudentPages.jsx';
export function QuizList() {
  const [quizzes, setQuizzes]     = useState([]);
  const [totalPages, setTotal]    = useState(0);
  const [loading, setLoading]     = useState(true);
  const [search, setSearch]       = useState('');
  const [subjectId, setSubjectId] = useState('');
  const [type, setType]           = useState('');
  const debouncedSearch           = useDebounce(search, 400);
  const { page, goToPage }        = usePagination();

  useEffect(() => {
    setLoading(true);
    quizApi.getAll({ page, size: 12, search: debouncedSearch, subjectId: subjectId || undefined, type: type || undefined })
      .then(r => { setQuizzes(r.data.data.content); setTotal(r.data.data.totalPages); })
      .catch(() => {})
      .finally(() => setLoading(false));
  }, [page, debouncedSearch, subjectId, type]);

  return (
    <div className="space-y-5">
      <div className="page-header">
        <h1 className="text-2xl font-black text-slate-900 dark:text-white">Browse Quizzes</h1>
        <Link to="/generate" className="btn-primary">✨ Generate with AI</Link>
      </div>

      {/* Filters */}
      <div className="card p-4 flex flex-wrap gap-3">
        <input value={search} onChange={e => setSearch(e.target.value)}
          placeholder="Search quizzes…" className="input max-w-xs" />
        <select value={subjectId} onChange={e => setSubjectId(e.target.value)} className="input w-40">
          <option value="">All Subjects</option>
          {SUBJECTS.map(s => <option key={s.id} value={s.id}>{s.name}</option>)}
        </select>
        <select value={type} onChange={e => setType(e.target.value)} className="input w-40">
          <option value="">All Types</option>
          {QUIZ_TYPES.map(t => <option key={t.value} value={t.value}>{t.label}</option>)}
        </select>
        {(search || subjectId || type) && (
          <button onClick={() => { setSearch(''); setSubjectId(''); setType(''); }}
            className="btn-secondary py-2 px-3 text-xs">✕ Clear</button>
        )}
      </div>

      {loading ? <PageLoader /> : (
        <>
          {quizzes.length === 0 ? (
            <EmptyState emoji="🔍" title="No quizzes found" description="Try adjusting your filters or generate one with AI" />
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
              {quizzes.map(q => {
                const subj = SUBJECTS.find(s => s.name === q.subjectName);
                return (
                  <div key={q.id} className="card p-5 hover:shadow-md hover:-translate-y-0.5 transition-all flex flex-col">
                    <div className="flex items-start justify-between mb-3">
                      <div className="w-10 h-10 rounded-xl flex items-center justify-center text-xl" style={{ background: subj?.bg ?? '#f1f5f9' }}>
                        {subj?.icon ?? '📝'}
                      </div>
                      <span className="badge bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300 text-xs">
                        {q.quizType}
                      </span>
                    </div>
                    <h3 className="font-bold text-slate-900 dark:text-slate-100 text-sm mb-1 line-clamp-2">{q.title}</h3>
                    <p className="text-xs text-slate-400 mb-3">{q.subjectName ?? 'General'} · {q.chapterName ?? ''}</p>
                    <div className="flex items-center gap-3 text-xs text-slate-500 mt-auto">
                      <span>⏱ {q.durationMinutes}m</span>
                      <span>❓ {q.totalQuestions}Q</span>
                      <span>⭐ {q.totalMarks} marks</span>
                    </div>
                    <Link to={`/quiz/${q.id}`} className="btn-primary mt-4 text-center text-sm py-2">
                      Start Quiz →
                    </Link>
                  </div>
                );
              })}
            </div>
          )}
          <Pagination page={page} totalPages={totalPages} onPageChange={goToPage} />
        </>
      )}
    </div>
  );
}