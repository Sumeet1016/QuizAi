// Profile page - placeholder for now
import { useSelector } from 'react-redux';
import { selectUser } from '../../store/slices/authSlice.js';
export default function ProfilePage() {
  const user = useSelector(selectUser);
  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-black text-slate-900 dark:text-white">My Profile 👤</h1>
      <div className="card p-8 max-w-lg">
        <div className="flex items-center gap-5 mb-6">
          <div className="w-16 h-16 rounded-full bg-gradient-to-br from-primary-700 to-accent-500 flex items-center justify-center text-white font-black text-2xl">
            {user?.name?.[0] ?? 'U'}
          </div>
          <div>
            <h2 className="text-xl font-black text-slate-900 dark:text-white">{user?.name}</h2>
            <p className="text-slate-400 text-sm">{user?.email}</p>
            <span className="badge bg-primary-100 text-primary-700 mt-1">{user?.role}</span>
          </div>
        </div>
        <p className="text-slate-400 text-sm">Profile editing coming soon.</p>
      </div>
    </div>
  );
}
