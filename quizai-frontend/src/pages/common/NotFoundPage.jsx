export default function NotFoundPage() {
  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900">
      <div className="text-center animate-slide-up">
        <div className="text-8xl mb-6">🔍</div>
        <h1 className="text-6xl font-black text-slate-900 dark:text-white mb-2">404</h1>
        <p className="text-xl text-slate-500 mb-8">Oops! This page doesn't exist.</p>
        <Link to="/dashboard" className="btn-primary py-3 px-8">← Back to Dashboard</Link>
      </div>
    </div>
  );
}