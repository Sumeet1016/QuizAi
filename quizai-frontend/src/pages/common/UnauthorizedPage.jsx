export default function UnauthorizedPage() {
  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900">
      <div className="text-center animate-slide-up">
        <div className="text-8xl mb-6">🚫</div>
        <h1 className="text-3xl font-black text-slate-900 dark:text-white mb-2">Access Denied</h1>
        <p className="text-slate-500 mb-8">You don't have permission to view this page.</p>
        <Link to="/dashboard" className="btn-primary py-3 px-8">← Back to Dashboard</Link>
      </div>
    </div>
  );
}