import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { quizApi, attemptApi, analyticsApi, bookmarkApi } from '../../api/index.js';
import { PageLoader, EmptyState, Pagination, StatusBadge, DifficultyBadge, ScoreRing } from '../../components/ui/index.jsx';
import { formatDate, timeAgo, round } from '../../utils/formatters.js';
import { SUBJECTS, QUIZ_TYPES } from '../../utils/constants.js';
import { useDebounce, usePagination } from '../../hooks/index.js';
import {
  LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip,
  ResponsiveContainer, AreaChart, Area
} from 'recharts';
import clsx from 'clsx';

// ══════════════════════════════════════════════════════════════════════════
//  QuizList
// ══════════════════════════════════════════════════════════════════════════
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

// ══════════════════════════════════════════════════════════════════════════
//  History
// ══════════════════════════════════════════════════════════════════════════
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

// ══════════════════════════════════════════════════════════════════════════
//  Leaderboard
// ══════════════════════════════════════════════════════════════════════════
// ══════════════════════════════════════════════════════════════════════════
// export function Leaderboard() {
//   const [data, setData]       = useState(null);
//   const [loading, setLoading] = useState(true);

//   useEffect(() => {
//     analyticsApi.leaderboard()
//       .then(r => setData(r.data.data))
//       .catch(() => {})
//       .finally(() => setLoading(false));
//   }, []);

//   if (loading) return <PageLoader />;

//   const entries = data?.entries ?? [];

//   return (
//     <div className="space-y-5">
//       <div className="page-header">
//         <h1 className="text-2xl font-black text-slate-900 dark:text-white">🏆 Leaderboard</h1>
//         <div className="badge bg-primary-100 text-primary-700 dark:bg-primary-900/30 dark:text-primary-400 px-3 py-1.5">
//           Your rank: <span className="font-black ml-1">#{data?.currentUserRank ?? '—'}</span>
//         </div>
//       </div>

//       {/* Top 3 podium */}
//       {entries.length >= 3 && (
//         <div className="card p-6">
//           <div className="flex items-end justify-center gap-4">
//             {[entries[1], entries[0], entries[2]].map((e, i) => {
//               const heights = ['h-24', 'h-32', 'h-20'];
//               const medals  = ['🥈', '🥇', '🥉'];
//               const colors  = ['bg-slate-100 dark:bg-slate-700', 'bg-amber-50 dark:bg-amber-900/20', 'bg-orange-50 dark:bg-orange-900/20'];
//               return (
//                 <div key={e.userId} className="flex flex-col items-center gap-2">
//                   <span className="text-2xl">{medals[i]}</span>
//                   <div className="font-bold text-sm text-slate-800 dark:text-slate-100">
//                     {(e.name ?? 'Unknown').split(' ')[0]}
//                   </div>
//                   <div className="font-black text-primary-600">{round(e.score)}%</div>
//                   <div className={clsx('w-20 rounded-t-xl flex items-center justify-center text-lg font-black', heights[i], colors[i])}>
//                     #{e.rank}
//                   </div>
//                 </div>
//               );
//             })}
//           </div>
//         </div>
//       )}

//       {/* Full table */}
//       <div className="table-wrapper">
//         {entries.length === 0 ? (
//           <EmptyState emoji="🏆" title="No rankings yet" description="Complete quizzes to appear on the leaderboard" />
//         ) : (
//           <table className="table">
//             <thead><tr><th>Rank</th><th>Student</th><th>Avg Score</th></tr></thead>
//             <tbody>
//               {entries.map(e => (
//                 <tr key={e.userId} className={clsx(e.userId === data?.currentUserId && 'bg-primary-50 dark:bg-primary-900/10')}>
//                   <td>
//                     <span className={clsx('font-black text-lg',
//                       e.rank === 1 ? 'text-amber-500' : e.rank === 2 ? 'text-slate-500' : e.rank === 3 ? 'text-orange-500' : 'text-slate-600 dark:text-slate-300')}>
//                       #{e.rank}
//                     </span>
//                   </td>
//                   <td>
//                     <div className="flex items-center gap-3">
//                       <div className="w-8 h-8 rounded-full bg-gradient-to-br from-primary-700 to-accent-500 flex items-center justify-center text-white font-bold text-xs">
//                         {e.name?.[0] ?? '?'}
//                       </div>
//                       <span className="font-semibold text-slate-800 dark:text-slate-100">{e.name ?? 'Unknown'}</span>
//                     </div>
//                   </td>
//                   <td><span className="font-black text-primary-700 dark:text-primary-400">{round(e.score)}%</span></td>
//                 </tr>
//               ))}
//             </tbody>
//           </table>
//         )}
//       </div>
//     </div>
//   );
// }

// ══════════════════════════════════════════════════════════════════════════
//  Bookmarks
// ══════════════════════════════════════════════════════════════════════════
export function Bookmarks() {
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

// ══════════════════════════════════════════════════════════════════════════
//  Performance
// ══════════════════════════════════════════════════════════════════════════
export function Performance() {
  const [data, setData]       = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    analyticsApi.dashboard()
      .then(r => setData(r.data.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <PageLoader />;

  // Build mock trend data from recent attempts
  const trendData = (data?.recentAttempts ?? [])
    .slice().reverse()
    .map((a, i) => ({ name: `Q${i + 1}`, score: round(a.percentage) }));

  const subjectData = SUBJECTS.map(s => ({
    subject: s.name,
    score:   round(data?.subjectWiseAvg?.[s.name] ?? 0),
    color:   s.color,
  }));

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-black text-slate-900 dark:text-white">📈 Performance Analytics</h1>

      {/* Stats */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="card p-5 text-center">
          <ScoreRing percentage={round(data?.averageScore ?? 0)} size={100} />
          <p className="text-xs text-slate-400 mt-2 font-medium">Average Score</p>
        </div>
        <div className="card p-5 text-center">
          <ScoreRing percentage={round(data?.bestScore ?? 0)} size={100} />
          <p className="text-xs text-slate-400 mt-2 font-medium">Best Score</p>
        </div>
        <div className="card p-5 flex flex-col items-center justify-center">
          <div className="text-4xl font-black text-primary-700 dark:text-primary-400">{data?.totalAttempts ?? 0}</div>
          <div className="text-xs text-slate-400 mt-1 font-medium">Total Attempts</div>
        </div>
        <div className="card p-5 flex flex-col items-center justify-center">
          <div className="text-4xl font-black text-amber-500">{data?.streak ?? 0}</div>
          <div className="text-xs text-slate-400 mt-1 font-medium">Day Streak 🔥</div>
        </div>
      </div>

      {/* Score trend */}
      {trendData.length > 0 && (
        <div className="card p-5">
          <h3 className="font-bold text-slate-800 dark:text-slate-100 mb-4">Score Trend (Recent Attempts)</h3>
          <ResponsiveContainer width="100%" height={200}>
            <AreaChart data={trendData}>
              <defs>
                <linearGradient id="scoreGrad" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%"  stopColor="#1d4ed8" stopOpacity={0.2} />
                  <stop offset="95%" stopColor="#1d4ed8" stopOpacity={0} />
                </linearGradient>
              </defs>
              <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
              <XAxis dataKey="name" tick={{ fontSize: 12 }} />
              <YAxis domain={[0, 100]} tick={{ fontSize: 11 }} />
              <Tooltip formatter={v => [`${v}%`]} contentStyle={{ borderRadius: 10 }} />
              <Area type="monotone" dataKey="score" stroke="#1d4ed8" strokeWidth={2} fill="url(#scoreGrad)" />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      )}

      {/* Subject breakdown */}
      <div className="card p-5">
        <h3 className="font-bold text-slate-800 dark:text-slate-100 mb-4">Subject Breakdown</h3>
        <div className="space-y-3">
          {subjectData.map(s => (
            <div key={s.subject} className="flex items-center gap-4">
              <div className="w-24 text-sm font-semibold text-slate-700 dark:text-slate-300 shrink-0">{s.subject}</div>
              <div className="flex-1 h-3 rounded-full bg-slate-100 dark:bg-slate-700">
                <div className="h-full rounded-full transition-all duration-700"
                  style={{ width: `${s.score}%`, background: s.color }} />
              </div>
              <div className="w-12 text-right text-sm font-black" style={{ color: s.color }}>{s.score}%</div>
            </div>
          ))}
        </div>
      </div>

      {/* Weak topics */}
      {data?.weakTopics?.length > 0 && (
        <div className="card p-5">
          <h3 className="font-bold text-slate-800 dark:text-slate-100 mb-3">⚠️ Topics to Improve</h3>
          <div className="flex flex-wrap gap-2">
            {data.weakTopics.map(t => (
              <span key={t} className="badge bg-red-50 text-red-600 dark:bg-red-900/20 dark:text-red-400 px-3 py-1.5">{t}</span>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}

export default QuizList;
