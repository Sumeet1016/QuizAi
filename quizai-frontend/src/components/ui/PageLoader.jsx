import { Loader } from "./index.jsx"; // important

export default function PageLoader() {
  return (
    <div className="flex items-center justify-center h-64">
      <div className="text-center space-y-3">
        <Loader size="lg" className="mx-auto" />
        <p className="text-sm text-slate-500">Loading…</p>
      </div>
    </div>
  );
}
