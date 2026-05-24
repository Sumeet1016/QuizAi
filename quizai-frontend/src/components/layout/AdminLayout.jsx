import { Outlet, NavLink } from 'react-router-dom';
import { useAuth, useTheme } from '../../hooks/index.js';
import clsx from 'clsx';

const ADMIN_NAV = [
  { to: '/admin',           icon: '📊', label: 'Dashboard',  exact: true },
  { to: '/admin/users',     icon: '👥', label: 'Users' },
  { to: '/admin/questions', icon: '❓', label: 'Questions' },
  { to: '/admin/quizzes',   icon: '📝', label: 'Quizzes' },
  { to: '/admin/analytics', icon: '📈', label: 'Analytics' },
];

export default function AdminLayout() {
  const { user, logout }     = useAuth();
  const { darkMode, toggle } = useTheme();

  return (
    <div className="flex h-screen overflow-hidden bg-slate-50 dark:bg-slate-900">

      {/* Admin Sidebar */}
      <aside className="w-60 shrink-0 flex flex-col bg-slate-900 dark:bg-slate-950 text-white">
        <div className="px-5 py-5 border-b border-slate-700">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 rounded-lg bg-gradient-to-br from-primary-700 to-accent-500 flex items-center justify-center font-black text-sm">Q</div>
            <div>
              <div className="font-black text-sm">QuizAI Admin</div>
              <div className="text-[10px] text-slate-400">{user?.role}</div>
            </div>
          </div>
        </div>

        <nav className="flex-1 py-4 px-3 space-y-0.5 overflow-y-auto">
          {ADMIN_NAV.map(({ to, icon, label, exact }) => (
            <NavLink
              key={to}
              to={to}
              end={exact}
              className={({ isActive }) => clsx(
                'flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition-all',
                isActive
                  ? 'bg-primary-700 text-white'
                  : 'text-slate-400 hover:bg-slate-700 hover:text-white'
              )}
            >
              <span>{icon}</span>
              <span>{label}</span>
            </NavLink>
          ))}
        </nav>

        <div className="px-3 pb-4 border-t border-slate-700 pt-3 space-y-1">
          <NavLink
            to="/dashboard"
            className="flex items-center gap-3 px-3 py-2 rounded-xl text-sm text-slate-400 hover:bg-slate-700 hover:text-white transition-all"
          >
            <span>🏠</span><span>Student View</span>
          </NavLink>
          <button
            onClick={toggle}
            className="flex items-center gap-3 w-full px-3 py-2 rounded-xl text-sm text-slate-400 hover:bg-slate-700 hover:text-white transition-all"
          >
            <span>{darkMode ? '☀️' : '🌙'}</span>
            <span>{darkMode ? 'Light' : 'Dark'} Mode</span>
          </button>
          <button
            onClick={logout}
            className="flex items-center gap-3 w-full px-3 py-2 rounded-xl text-sm text-red-400 hover:bg-red-900/30 transition-all"
          >
            <span>🚪</span><span>Logout</span>
          </button>

          <div className="flex items-center gap-3 px-3 py-2 mt-2">
            <div className="w-7 h-7 rounded-full bg-gradient-to-br from-primary-700 to-accent-500 flex items-center justify-center text-white font-bold text-xs">
              {user?.name?.[0] ?? 'A'}
            </div>
            <div className="min-w-0">
              <p className="text-xs font-semibold truncate">{user?.name}</p>
              <p className="text-[10px] text-slate-400 truncate">{user?.email}</p>
            </div>
          </div>
        </div>
      </aside>

      {/* Admin main content */}
      <div className="flex-1 flex flex-col min-w-0 overflow-hidden">
        <header className="h-14 shrink-0 bg-white dark:bg-slate-800 border-b border-slate-200 dark:border-slate-700 flex items-center px-6">
          <h1 className="font-bold text-slate-800 dark:text-slate-100">Admin Panel</h1>
        </header>
        <main className="flex-1 overflow-y-auto p-6">
          <div className="max-w-7xl mx-auto animate-fade-in">
            <Outlet />
          </div>
        </main>
      </div>
    </div>
  );
}
