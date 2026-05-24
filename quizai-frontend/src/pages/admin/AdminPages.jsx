import { useEffect, useState } from 'react';
import { adminApi, questionApi, quizApi } from '../../api/index.js';
import { PageLoader, EmptyState, Pagination, StatusBadge, ConfirmDialog, Modal, StatCard } from '../../components/ui/index.jsx';
import { formatDate, timeAgo, round } from '../../utils/formatters.js';
import { usePagination, useDebounce, useAsync } from '../../hooks/index.js';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, LineChart, Line, CartesianGrid } from 'recharts';
import toast from 'react-hot-toast';
import clsx from 'clsx';

// ══════════════════════════════════════════════════════════════════════════
//  AdminDashboard
// ══════════════════════════════════════════════════════════════════════════
export default function AdminDashboard() {
  const [analytics, setAnalytics] = useState(null);
  const [loading, setLoading]     = useState(true);

  useEffect(() => {
    adminApi.getAnalytics()
      .then(r => setAnalytics(r.data.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <PageLoader />;

  const regData = Object.entries(analytics?.userRegistrationsByDate ?? {}).map(([date, count]) => ({
    date: date.slice(5), count
  }));

  const subjectData = Object.entries(analytics?.attemptsBySubject ?? {}).map(([name, count]) => ({ name, count }));

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-black text-slate-900 dark:text-white">Admin Dashboard 📊</h1>

      {/* Stats */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard icon="👥" label="Total Users"     value={analytics?.totalUsers     ?? 0} color="primary" />
        <StatCard icon="📋" label="Total Attempts"  value={analytics?.totalAttempts  ?? 0} color="success" />
        <StatCard icon="❓" label="Total Questions" value={analytics?.totalQuestions ?? 0} color="warning" />
        <StatCard icon="📝" label="Total Quizzes"   value={analytics?.totalQuizzes   ?? 0} color="danger"  />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Registrations chart */}
        <div className="card p-5">
          <h3 className="font-bold text-slate-800 dark:text-slate-100 mb-4">New Registrations (7 days)</h3>
          <ResponsiveContainer width="100%" height={180}>
            <LineChart data={regData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
              <XAxis dataKey="date" tick={{ fontSize: 11 }} />
              <YAxis tick={{ fontSize: 11 }} />
              <Tooltip contentStyle={{ borderRadius: 10 }} />
              <Line type="monotone" dataKey="count" stroke="#1d4ed8" strokeWidth={2} dot={{ r: 4 }} />
            </LineChart>
          </ResponsiveContainer>
        </div>

        {/* Attempts by subject */}
        <div className="card p-5">
          <h3 className="font-bold text-slate-800 dark:text-slate-100 mb-4">Attempts by Subject</h3>
          <ResponsiveContainer width="100%" height={180}>
            <BarChart data={subjectData} barSize={40}>
              <XAxis dataKey="name" tick={{ fontSize: 11 }} axisLine={false} tickLine={false} />
              <YAxis tick={{ fontSize: 11 }} axisLine={false} tickLine={false} />
              <Tooltip contentStyle={{ borderRadius: 10 }} />
              <Bar dataKey="count" fill="#1d4ed8" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}

// ══════════════════════════════════════════════════════════════════════════
//  ManageUsers
// ══════════════════════════════════════════════════════════════════════════
export function ManageUsers() {
  const [users, setUsers]         = useState([]);
  const [totalPages, setTotal]    = useState(0);
  const [loading, setLoading]     = useState(true);
  const [search, setSearch]       = useState('');
  const [confirmBan, setConfirmBan] = useState(null); // { id, name, banned }
  const debouncedSearch           = useDebounce(search, 400);
  const { page, goToPage }        = usePagination();

  const fetchUsers = () => {
    setLoading(true);
    adminApi.getUsers({ page, size: 20, search: debouncedSearch })
      .then(r => { setUsers(r.data.data.content); setTotal(r.data.data.totalPages); })
      .catch(() => toast.error('Failed to load users'))
      .finally(() => setLoading(false));
  };

  useEffect(() => { fetchUsers(); }, [page, debouncedSearch]);

  const handleBanToggle = async () => {
    if (!confirmBan) return;
    try {
      if (confirmBan.banned) {
        await adminApi.unbanUser(confirmBan.id);
        toast.success(`${confirmBan.name} has been unbanned.`);
      } else {
        await adminApi.banUser(confirmBan.id);
        toast.success(`${confirmBan.name} has been banned.`);
      }
      fetchUsers();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Action failed');
    } finally {
      setConfirmBan(null);
    }
  };

  return (
    <div className="space-y-5">
      <div className="page-header">
        <h1 className="text-2xl font-black text-slate-900 dark:text-white">Manage Users 👥</h1>
        <span className="badge bg-primary-100 text-primary-700 px-3 py-1.5">{users.length} shown</span>
      </div>

      <div className="card p-4">
        <input value={search} onChange={e => setSearch(e.target.value)}
          placeholder="Search by name or email…" className="input max-w-sm" />
      </div>

      {loading ? <PageLoader /> : (
        <>
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr><th>User</th><th>Role</th><th>Status</th><th>Joined</th><th>Actions</th></tr>
              </thead>
              <tbody>
                {users.map(u => (
                  <tr key={u.id}>
                    <td>
                      <div className="flex items-center gap-3">
                        <div className="w-8 h-8 rounded-full bg-gradient-to-br from-primary-700 to-accent-500 flex items-center justify-center text-white font-bold text-xs shrink-0">
                          {u.name?.[0] ?? 'U'}
                        </div>
                        <div>
                          <p className="font-semibold text-slate-800 dark:text-slate-100 text-sm">{u.name}</p>
                          <p className="text-xs text-slate-400">{u.email}</p>
                        </div>
                      </div>
                    </td>
                    <td>
                      <span className={clsx('badge', u.role === 'ADMIN' || u.role === 'SUPER_ADMIN'
                        ? 'bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-400'
                        : 'bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300')}>
                        {u.role}
                      </span>
                    </td>
                    <td>
                      {!u.verified && <span className="badge bg-amber-100 text-amber-700 mr-1">Unverified</span>}
                      <span className={clsx('badge', u.banned ? 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400' : 'bg-emerald-100 text-emerald-700 dark:bg-emerald-900/30 dark:text-emerald-400')}>
                        {u.banned ? 'Banned' : 'Active'}
                      </span>
                    </td>
                    <td className="text-xs text-slate-400">—</td>
                    <td>
                      {u.role === 'STUDENT' && (
                        <button
                          onClick={() => setConfirmBan({ id: u.id, name: u.name, banned: u.banned })}
                          className={clsx('text-xs font-semibold px-3 py-1 rounded-lg transition-colors',
                            u.banned ? 'bg-emerald-50 text-emerald-600 hover:bg-emerald-100' : 'bg-red-50 text-red-600 hover:bg-red-100')}
                        >{u.banned ? 'Unban' : 'Ban'}</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={page} totalPages={totalPages} onPageChange={goToPage} />
        </>
      )}

      <ConfirmDialog
        open={!!confirmBan}
        title={confirmBan?.banned ? 'Unban User' : 'Ban User'}
        message={confirmBan?.banned
          ? `Are you sure you want to unban ${confirmBan?.name}? They will regain full access.`
          : `Are you sure you want to ban ${confirmBan?.name}? They will not be able to log in.`}
        confirmLabel={confirmBan?.banned ? 'Yes, Unban' : 'Yes, Ban'}
        danger={!confirmBan?.banned}
        onConfirm={handleBanToggle}
        onCancel={() => setConfirmBan(null)}
      />
    </div>
  );
}

// ══════════════════════════════════════════════════════════════════════════
//  ManageQuestions
// ══════════════════════════════════════════════════════════════════════════
export function ManageQuestions() {
  const [questions, setQuestions] = useState([]);
  const [totalPages, setTotal]    = useState(0);
  const [loading, setLoading]     = useState(true);
  const [deleteId, setDeleteId]   = useState(null);
  const { page, goToPage }        = usePagination();

  const fetchQuestions = () => {
    setLoading(true);
    questionApi.getAll({ page, size: 20 })
      .then(r => { setQuestions(r.data.data.content); setTotal(r.data.data.totalPages); })
      .catch(() => {})
      .finally(() => setLoading(false));
  };

  useEffect(fetchQuestions, [page]);

  const handleDelete = async () => {
    if (!deleteId) return;
    try {
      await questionApi.delete(deleteId);
      toast.success('Question deleted');
      fetchQuestions();
    } catch { toast.error('Delete failed'); }
    finally { setDeleteId(null); }
  };

  return (
    <div className="space-y-5">
      <div className="page-header">
        <h1 className="text-2xl font-black text-slate-900 dark:text-white">Question Bank ❓</h1>
      </div>

      {loading ? <PageLoader /> : (
        <>
          <div className="table-wrapper">
            <table className="table">
              <thead><tr><th>Question</th><th>Type</th><th>Difficulty</th><th>Chapter</th><th>Source</th><th></th></tr></thead>
              <tbody>
                {questions.map(q => (
                  <tr key={q.id}>
                    <td className="max-w-sm">
                      <p className="text-sm font-medium text-slate-800 dark:text-slate-100 truncate max-w-xs">{q.content}</p>
                    </td>
                    <td><span className="badge bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300 text-xs">{q.questionType?.replace('_', ' ')}</span></td>
                    <td>
                      <span className={clsx('badge text-xs',
                        q.difficulty === 'EASY' ? 'badge-easy' : q.difficulty === 'MEDIUM' ? 'badge-medium' : 'badge-hard')}>
                        {q.difficulty}
                      </span>
                    </td>
                    <td className="text-xs text-slate-400">{q.chapterName ?? '—'}</td>
                    <td><span className={clsx('badge text-xs', q.aiGenerated ? 'bg-purple-100 text-purple-700' : 'bg-blue-100 text-blue-700')}>{q.aiGenerated ? 'AI' : 'Manual'}</span></td>
                    <td>
                      <button onClick={() => setDeleteId(q.id)}
                        className="text-xs text-red-500 hover:text-red-700 font-semibold">Delete</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={page} totalPages={totalPages} onPageChange={goToPage} />
        </>
      )}

      <ConfirmDialog open={!!deleteId} title="Delete Question"
        message="Are you sure? This cannot be undone."
        confirmLabel="Delete" danger
        onConfirm={handleDelete} onCancel={() => setDeleteId(null)} />
    </div>
  );
}

// ══════════════════════════════════════════════════════════════════════════
//  ManageQuizzes
// ══════════════════════════════════════════════════════════════════════════
export function ManageQuizzes() {
  const [quizzes, setQuizzes]   = useState([]);
  const [totalPages, setTotal]  = useState(0);
  const [loading, setLoading]   = useState(true);
  const { page, goToPage }      = usePagination();

  const fetchQuizzes = () => {
    setLoading(true);
    quizApi.getAll({ page, size: 15 })
      .then(r => { setQuizzes(r.data.data.content); setTotal(r.data.data.totalPages); })
      .catch(() => {})
      .finally(() => setLoading(false));
  };

  useEffect(fetchQuizzes, [page]);

  const togglePublish = async (id) => {
    await quizApi.togglePublish(id);
    fetchQuizzes();
    toast.success('Publish status updated');
  };

  return (
    <div className="space-y-5">
      <div className="page-header">
        <h1 className="text-2xl font-black text-slate-900 dark:text-white">Manage Quizzes 📝</h1>
      </div>

      {loading ? <PageLoader /> : (
        <>
          <div className="table-wrapper">
            <table className="table">
              <thead><tr><th>Title</th><th>Type</th><th>Questions</th><th>Duration</th><th>Status</th><th>Actions</th></tr></thead>
              <tbody>
                {quizzes.map(q => (
                  <tr key={q.id}>
                    <td className="font-semibold text-slate-800 dark:text-slate-100">{q.title}</td>
                    <td><span className="badge bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300 text-xs">{q.quizType}</span></td>
                    <td className="text-slate-600 dark:text-slate-300">{q.totalQuestions}</td>
                    <td className="text-slate-500">{q.durationMinutes}m</td>
                    <td>
                      <span className={clsx('badge text-xs', q.published ? 'bg-emerald-100 text-emerald-700' : 'bg-amber-100 text-amber-700')}>
                        {q.published ? 'Published' : 'Draft'}
                      </span>
                    </td>
                    <td>
                      <button onClick={() => togglePublish(q.id)}
                        className="text-xs font-semibold text-primary-600 hover:text-primary-800 dark:hover:text-primary-400">
                        {q.published ? 'Unpublish' : 'Publish'}
                      </button>
                    </td>
                  </tr>
                ))}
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
//  AdminAnalytics (alias to AdminDashboard for now)
// ══════════════════════════════════════════════════════════════════════════
export function AdminAnalytics() {
  return <AdminDashboard />;
}

export default AdminDashboard;
