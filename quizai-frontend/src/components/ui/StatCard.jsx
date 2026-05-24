export default function StatCard({ icon, label, value, delta, color = 'primary' }) {
  const colorMap = {
    primary: 'from-primary-700 to-accent-500',
    success: 'from-emerald-500 to-teal-500',
    warning: 'from-amber-500 to-orange-500',
    danger:  'from-red-500 to-pink-500',
  };
  return (
    <div className="card p-5 hover:shadow-md transition-shadow">
      <div className={clsx('w-10 h-10 rounded-xl bg-gradient-to-br flex items-center justify-center text-xl mb-3', colorMap[color])}>
        {icon}
      </div>
      <div className="text-2xl font-black text-slate-900 dark:text-slate-100">{value}</div>
      <div className="text-sm text-slate-500 dark:text-slate-400 mt-0.5">{label}</div>
      {delta && <div className="text-xs text-emerald-600 dark:text-emerald-400 font-semibold mt-1">{delta}</div>}
    </div>
  );
}