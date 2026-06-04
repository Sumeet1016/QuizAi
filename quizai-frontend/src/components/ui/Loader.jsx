import clsx from "clsx";

export default function Loader({ size = 'md', className = '' }) {
  const sz = { sm: 'w-4 h-4 border-2', md: 'w-8 h-8 border-2', lg: 'w-12 h-12 border-3' }[size];
  return (
    <div className={clsx('animate-spin rounded-full border-slate-200 border-t-primary-600', sz, className)} />
  );
}

