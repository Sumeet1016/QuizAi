import { Outlet, NavLink, useNavigate } from 'react-router-dom';
import { useSelector } from 'react-redux';
import { useState, useEffect } from 'react';
import { useAuth, useTheme } from '../../hooks/index.js';
import { notificationApi } from '../../api/index.js';
import clsx from 'clsx';

const NAV_ITEMS = [
  { to: "/dashboard", icon: "🏠", label: "Dashboard" },
  { to: "/generate", icon: "✨", label: "AI Generate" },
  { to: "/quizzes", icon: "📝", label: "Browse Quizzes" },
  { to: "/history", icon: "📊", label: "My History" },
  { to: "/performance", icon: "📈", label: "Performance" },
  { to: "/leaderboard", icon: "🏆", label: "Leaderboard" },
  { to: "/bookmarks", icon: "🔖", label: "Bookmarks" },
  { to: "/profile", icon: "👤", label: "Profile" },
  { to: "/classrooms", icon: "📚", label: "My Classrooms" },
];

export default function StudentLayout() {
  const { user, logout }      = useAuth();
  const { darkMode, toggle }  = useTheme();
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const [unread, setUnread]   = useState(0);

  // Fetch unread notification count
  useEffect(() => {
    notificationApi.unreadCount()
      .then(r => setUnread(r.data.data || 0))
      .catch(() => {});
  }, []);

  const initials = user?.name
    ? user.name.split(' ').map(w => w[0]).join('').toUpperCase().slice(0, 2)
    : 'U';

  return (
    <div className="flex h-screen overflow-hidden bg-slate-50 dark:bg-slate-900">

      {/* ── Sidebar ──────────────────────────────────────────────────── */}
      <aside className={clsx(
        'flex flex-col bg-white dark:bg-slate-800 border-r border-slate-200 dark:border-slate-700',
        'transition-all duration-300 shrink-0',
        sidebarOpen ? 'w-60' : 'w-16'
      )}>
        {/* Logo */}
        <div className="flex items-center gap-3 px-4 py-5 border-b border-slate-200 dark:border-slate-700">
          <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-primary-700 to-accent-500 flex items-center justify-center text-white font-black text-sm shrink-0">
            Q
          </div>
          {sidebarOpen && (
            <span className="font-black text-lg gradient-text">QuizAI</span>
          )}
        </div>

        {/* Nav links */}
        <nav className="flex-1 py-4 px-2 space-y-0.5 overflow-y-auto">
          {NAV_ITEMS.map(({ to, icon, label }) => (
            <NavLink
              key={to}
              to={to}
              className={({ isActive }) => clsx(
                'flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition-all duration-150',
                isActive
                  ? 'bg-primary-50 dark:bg-primary-900/30 text-primary-700 dark:text-primary-400'
                  : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-700'
              )}
            >
              <span className="text-base shrink-0">{icon}</span>
              {sidebarOpen && <span className="truncate">{label}</span>}
            </NavLink>
          ))}
        </nav>

        {/* Dark mode + user */}
        <div className="px-2 pb-4 space-y-2 border-t border-slate-200 dark:border-slate-700 pt-3">
          <button
            onClick={toggle}
            className="flex items-center gap-3 w-full px-3 py-2 rounded-xl text-sm text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-700 transition-all"
          >
            <span className="text-base shrink-0">{darkMode ? '☀️' : '🌙'}</span>
            {sidebarOpen && <span>{darkMode ? 'Light Mode' : 'Dark Mode'}</span>}
          </button>

          <button
            onClick={logout}
            className="flex items-center gap-3 w-full px-3 py-2 rounded-xl text-sm text-red-500 hover:bg-red-50 dark:hover:bg-red-900/20 transition-all"
          >
            <span className="text-base shrink-0">🚪</span>
            {sidebarOpen && <span>Logout</span>}
          </button>

          {/* User avatar */}
          <div className={clsx('flex items-center gap-3 px-3 py-2 mt-2 rounded-xl bg-slate-50 dark:bg-slate-700', !sidebarOpen && 'justify-center')}>
            <div className="w-8 h-8 rounded-full bg-gradient-to-br from-primary-700 to-accent-500 flex items-center justify-center text-white font-bold text-xs shrink-0">
              {initials}
            </div>
            {sidebarOpen && (
              <div className="min-w-0">
                <p className="text-xs font-semibold text-slate-800 dark:text-slate-100 truncate">{user?.name}</p>
                <p className="text-[10px] text-slate-400 truncate">{user?.email}</p>
              </div>
            )}
          </div>
        </div>
      </aside>

      {/* ── Main area ────────────────────────────────────────────────── */}
      <div className="flex-1 flex flex-col min-w-0 overflow-hidden">

        {/* Top bar */}
        <header className="h-14 shrink-0 bg-white dark:bg-slate-800 border-b border-slate-200 dark:border-slate-700 flex items-center px-4 gap-4">
          <button
            onClick={() => setSidebarOpen(!sidebarOpen)}
            className="p-2 rounded-lg text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-700 transition-all"
          >
            ☰
          </button>

          <div className="flex-1" />

          {/* Notification bell */}
          <button className="relative p-2 rounded-lg text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-700 transition-all">
            🔔
            {unread > 0 && (
              <span className="absolute top-1 right-1 w-4 h-4 rounded-full bg-red-500 text-white text-[9px] font-bold flex items-center justify-center">
                {unread > 9 ? '9+' : unread}
              </span>
            )}
          </button>
        </header>

        {/* Page content */}
        <main className="flex-1 overflow-y-auto p-6">
          <div className="max-w-7xl mx-auto animate-fade-in">
            <Outlet />
          </div>
        </main>
      </div>
    </div>
  );
}
