// src/pages/student/Leaderboard.jsx
import { useLeaderboard } from "../../hooks/useLeaderboard.js";
import { PageLoader, EmptyState } from "../../components/ui/index.jsx";
import { round } from "../../utils/formatters.js";
import clsx from "clsx";

export default function Leaderboard() {
    // ✅ Use the imported hook
    const { data, loading, error } = useLeaderboard();

    if (loading) return <PageLoader />;
    
    if (error) {
        return (
            <div className="card p-8 text-center">
                <div className="text-red-500 text-lg font-semibold mb-2">
                    ⚠️ Error Loading Leaderboard
                </div>
                <p className="text-slate-600 dark:text-slate-400">{error}</p>
                <button 
                    onClick={() => window.location.reload()}
                    className="mt-4 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors"
                >
                    Retry
                </button>
            </div>
        );
    }

    const entries = data?.entries ?? [];
    const currentUserId = data?.currentUserId;
    const currentUserRank = data?.currentUserRank;

    // Helper function to get display name (supports both name and userName)
    const getDisplayName = (entry) => {
        return entry?.name ?? entry?.userName ?? "Unknown";
    };

    return (
        <div className="space-y-5">
            {/* ── Header ──────────────────────────────────────────────────── */}
            <div className="page-header">
                <div>
                    <h1 className="text-2xl font-black text-slate-900 dark:text-white">
                        🏆 Leaderboard
                    </h1>
                    <p className="text-slate-500 text-sm mt-0.5">
                        Top performers across all quizzes
                    </p>
                </div>
                <div className="badge bg-primary-100 text-primary-700 dark:bg-primary-900/30 dark:text-primary-400 px-3 py-1.5">
                    Your rank:{" "}
                    <span className="font-black ml-1">
                        #{currentUserRank ?? "—"}
                    </span>
                </div>
            </div>

            {/* ── Top 3 Podium ───────────────────────────────────────────── */}
            {entries.length >= 3 && (
                <div className="card p-6">
                    <div className="flex items-end justify-center gap-4">
                        {[entries[1], entries[0], entries[2]].map((e, i) => {
                            const heights = ["h-24", "h-32", "h-20"];
                            const medals = ["🥈", "🥇", "🥉"];
                            const colors = [
                                "bg-slate-100 dark:bg-slate-700",
                                "bg-amber-50 dark:bg-amber-900/20",
                                "bg-orange-50 dark:bg-orange-900/20",
                            ];
                            const displayName = getDisplayName(e);
                            
                            return (
                                <div
                                    key={e.userId}
                                    className="flex flex-col items-center gap-2"
                                >
                                    <span className="text-2xl">{medals[i]}</span>
                                    <div className="font-bold text-sm text-slate-800 dark:text-slate-100">
                                        {displayName.split(" ")[0]}
                                    </div>
                                    <div className="font-black text-primary-600">
                                        {round(e.score)}%
                                    </div>
                                    <div
                                        className={clsx(
                                            "w-20 rounded-t-xl flex items-center justify-center text-lg font-black",
                                            heights[i],
                                            colors[i],
                                        )}
                                    >
                                        #{e.rank}
                                    </div>
                                </div>
                            );
                        })}
                    </div>
                </div>
            )}

            {/* ── Full Table ────────────────────────────────────────────── */}
            <div className="table-wrapper">
                {entries.length === 0 ? (
                    <EmptyState
                        emoji="🏆"
                        title="No rankings yet"
                        description="Complete quizzes to appear on the leaderboard"
                    />
                ) : (
                    <table className="table">
                        <thead>
                            <tr>
                                <th>Rank</th>
                                <th>Student</th>
                                <th>Avg Score</th>
                            </tr>
                        </thead>
                        <tbody>
                            {entries.map((e) => {
                                const displayName = getDisplayName(e);
                                const isCurrentUser = e.userId === currentUserId;
                                
                                return (
                                    <tr
                                        key={e.userId}
                                        className={clsx(
                                            isCurrentUser &&
                                                "bg-primary-50 dark:bg-primary-900/10",
                                        )}
                                    >
                                        <td>
                                            <span
                                                className={clsx(
                                                    "font-black text-lg",
                                                    e.rank === 1
                                                        ? "text-amber-500"
                                                        : e.rank === 2
                                                        ? "text-slate-500"
                                                        : e.rank === 3
                                                        ? "text-orange-500"
                                                        : "text-slate-600 dark:text-slate-300",
                                                )}
                                            >
                                                #{e.rank}
                                            </span>
                                        </td>
                                        <td>
                                            <div className="flex items-center gap-3">
                                                <div className="w-8 h-8 rounded-full bg-gradient-to-br from-primary-700 to-accent-500 flex items-center justify-center text-white font-bold text-xs">
                                                    {displayName?.[0] ?? "?"}
                                                </div>
                                                <span className="font-semibold text-slate-800 dark:text-slate-100">
                                                    {displayName}
                                                    {isCurrentUser && (
                                                        <span className="ml-2 text-xs text-primary-600 font-normal">
                                                            (You)
                                                        </span>
                                                    )}
                                                </span>
                                            </div>
                                        </td>
                                        <td>
                                            <span className="font-black text-primary-700 dark:text-primary-400">
                                                {round(e.score)}%
                                            </span>
                                        </td>
                                    </tr>
                                );
                            })}
                        </tbody>
                    </table>
                )}
            </div>

            {/* ── Stats Footer ───────────────────────────────────────────── */}
            {entries.length > 0 && (
                <div className="flex justify-between items-center text-sm text-slate-500 dark:text-slate-400">
                    <span>
                        Showing {entries.length} participants
                    </span>
                    <span>
                        Total participants: {data?.totalParticipants ?? entries.length}
                    </span>
                </div>
            )}
        </div>
    );
}