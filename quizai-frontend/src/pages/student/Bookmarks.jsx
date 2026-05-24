export { Bookmarks as default } from './StudentPages.jsx';
export  function Bookmarks() {
  const [bookmarks, setBookmarks] = useState([]);
  const [loading, setLoading]     = useState(true);

  useEffect(() => {
    bookmarkApi.getAll()
      .then(r => setBookmarks(r.data.data ?? []))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  const removeBookmark = async (qId) => {
    await bookmarkApi.toggle(qId);
    setBookmarks(b => b.filter(q => q.id !== qId));
  };

  if (loading) return <PageLoader />;

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-black text-slate-900 dark:text-white">🔖 Bookmarks</h1>
      {bookmarks.length === 0 ? (
        <EmptyState emoji="🔖" title="No bookmarks yet" description="Bookmark questions during quiz review to study them later" />
      ) : (
        <div className="space-y-3">
          {bookmarks.map((q, i) => (
            <div key={q.id} className="card p-5">
              <div className="flex items-start justify-between gap-4">
                <div className="flex-1">
                  <div className="flex items-center gap-2 mb-2">
                    <DifficultyBadge difficulty={q.difficulty} />
                    <span className="badge bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300">{q.questionType?.replace('_', ' ')}</span>
                  </div>
                  <p className="text-sm font-medium text-slate-800 dark:text-slate-100 leading-relaxed">{q.content}</p>
                </div>
                <button onClick={() => removeBookmark(q.id)}
                  className="text-slate-300 hover:text-red-400 transition-colors text-lg shrink-0">🔖</button>
              </div>
              {q.explanation && (
                <div className="mt-3 pt-3 border-t border-slate-100 dark:border-slate-700 text-xs text-slate-500">
                  💡 {q.explanation}
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}