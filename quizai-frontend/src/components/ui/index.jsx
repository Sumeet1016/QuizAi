import clsx from 'clsx';

// ══════════════════════════════════════════════════════════════════════════
//  Loader
// ══════════════════════════════════════════════════════════════════════════
export function Loader({ size = 'md', className = '' }) {
  const sz = { sm: 'w-4 h-4 border-2', md: 'w-8 h-8 border-2', lg: 'w-12 h-12 border-3' }[size];
  return (
    <div className={clsx('animate-spin rounded-full border-slate-200 border-t-primary-600', sz, className)} />
  );
}



// ══════════════════════════════════════════════════════════════════════════
//  Badge
// ══════════════════════════════════════════════════════════════════════════
export function DifficultyBadge({ difficulty }) {
  const map = {
    EASY:   'badge badge-easy',
    MEDIUM: 'badge badge-medium',
    HARD:   'badge badge-hard',
  };
  return (
    <span className={map[difficulty] ?? 'badge'}>
      {difficulty}
    </span>
  );
}

export function StatusBadge({ status }) {
  const map = {
    COMPLETED:   'bg-emerald-100 text-emerald-700 dark:bg-emerald-900/30 dark:text-emerald-400',
    IN_PROGRESS: 'bg-blue-100    text-blue-700    dark:bg-blue-900/30    dark:text-blue-400',
    TIMED_OUT:   'bg-red-100     text-red-700     dark:bg-red-900/30     dark:text-red-400',
  };
  return (
    <span className={clsx('badge', map[status] ?? 'bg-slate-100 text-slate-600')}>
      {status?.replace('_', ' ')}
    </span>
  );
}

// ══════════════════════════════════════════════════════════════════════════
//  Modal
// ══════════════════════════════════════════════════════════════════════════
export function Modal({ open, onClose, title, children, size = 'md' }) {
  if (!open) return null;
  const widths = { sm: 'max-w-sm', md: 'max-w-lg', lg: 'max-w-2xl', xl: 'max-w-4xl' };
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
      {/* Backdrop */}
      <div className="absolute inset-0 bg-black/50 backdrop-blur-sm" onClick={onClose} />
      {/* Panel */}
      <div className={clsx('relative bg-white dark:bg-slate-800 rounded-2xl shadow-2xl w-full', widths[size])}>
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-200 dark:border-slate-700">
          <h2 className="font-bold text-slate-900 dark:text-slate-100">{title}</h2>
          <button
            onClick={onClose}
            className="w-8 h-8 rounded-lg flex items-center justify-center text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-700 transition-all"
          >✕</button>
        </div>
        <div className="px-6 py-5">{children}</div>
      </div>
    </div>
  );
}

// ══════════════════════════════════════════════════════════════════════════
//  Pagination
// ══════════════════════════════════════════════════════════════════════════
export function Pagination({ page, totalPages, onPageChange }) {
  if (totalPages <= 1) return null;
  return (
    <div className="flex items-center justify-center gap-2 mt-6">
      <button
        onClick={() => onPageChange(page - 1)}
        disabled={page === 0}
        className="btn-secondary py-1.5 px-3 text-xs disabled:opacity-40"
      >← Prev</button>

      {Array.from({ length: Math.min(totalPages, 7) }, (_, i) => {
        const p = totalPages <= 7 ? i : i; // simplified
        return (
          <button
            key={p}
            onClick={() => onPageChange(p)}
            className={clsx(
              'w-8 h-8 rounded-lg text-sm font-medium transition-all',
              p === page
                ? 'bg-primary-700 text-white'
                : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-700'
            )}
          >{p + 1}</button>
        );
      })}

      <button
        onClick={() => onPageChange(page + 1)}
        disabled={page >= totalPages - 1}
        className="btn-secondary py-1.5 px-3 text-xs disabled:opacity-40"
      >Next →</button>
    </div>
  );
}

// ══════════════════════════════════════════════════════════════════════════
//  StatCard
// ══════════════════════════════════════════════════════════════════════════
export function StatCard({ icon, label, value, delta, color = 'primary' }) {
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

// ══════════════════════════════════════════════════════════════════════════
//  EmptyState
// ══════════════════════════════════════════════════════════════════════════
export function EmptyState({ emoji = '📭', title, description, action }) {
  return (
    <div className="flex flex-col items-center justify-center py-16 text-center">
      <div className="text-5xl mb-4">{emoji}</div>
      <h3 className="font-bold text-slate-800 dark:text-slate-100 text-lg mb-1">{title}</h3>
      {description && <p className="text-slate-500 text-sm mb-5 max-w-xs">{description}</p>}
      {action}
    </div>
  );
}

// ══════════════════════════════════════════════════════════════════════════
//  ConfirmDialog
// ══════════════════════════════════════════════════════════════════════════
export function ConfirmDialog({ open, title, message, onConfirm, onCancel, confirmLabel = 'Confirm', danger = false }) {
  return (
    <Modal open={open} onClose={onCancel} title={title} size="sm">
      <p className="text-sm text-slate-600 dark:text-slate-300 mb-5">{message}</p>
      <div className="flex justify-end gap-3">
        <button className="btn-secondary" onClick={onCancel}>Cancel</button>
        <button className={danger ? 'btn-danger' : 'btn-primary'} onClick={onConfirm}>
          {confirmLabel}
        </button>
      </div>
    </Modal>
  );
}

// ══════════════════════════════════════════════════════════════════════════
//  ScoreRing — circular score display
// ══════════════════════════════════════════════════════════════════════════
export function ScoreRing({ percentage, size = 120 }) {
  const r    = (size / 2) - 10;
  const circ = 2 * Math.PI * r;
  const dash = (percentage / 100) * circ;
  const color = percentage >= 75 ? '#10b981' : percentage >= 50 ? '#f59e0b' : '#ef4444';

  return (
    <svg width={size} height={size} viewBox={`0 0 ${size} ${size}`}>
      <circle cx={size/2} cy={size/2} r={r} fill="none" stroke="#e2e8f0" strokeWidth={10} />
      <circle
        cx={size/2} cy={size/2} r={r}
        fill="none" stroke={color} strokeWidth={10}
        strokeDasharray={`${dash} ${circ - dash}`}
        strokeLinecap="round"
        transform={`rotate(-90 ${size/2} ${size/2})`}
        style={{ transition: 'stroke-dasharray 0.8s ease' }}
      />
      <text x={size/2} y={size/2 - 4}  textAnchor="middle" fontSize={size * 0.17} fontWeight="800" fill={color}>
        {Math.round(percentage)}%
      </text>
      <text x={size/2} y={size/2 + 14} textAnchor="middle" fontSize={size * 0.09} fill="#94a3b8">
        Score
      </text>
    </svg>
  );
}

export { default as PageLoader } from "./PageLoader.jsx";
