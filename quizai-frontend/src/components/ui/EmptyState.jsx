export default function EmptyState({ emoji = "📭", title, description, action }) {
  return (
    <div className="flex flex-col items-center justify-center py-16 text-center">
      <div className="text-5xl mb-4">{emoji}</div>
      <h3 className="font-bold text-slate-800 dark:text-slate-100 text-lg mb-1">
        {title}
      </h3>
      {description && (
        <p className="text-slate-500 text-sm mb-5 max-w-xs">{description}</p>
      )}
      {action}
    </div>
  );
}
