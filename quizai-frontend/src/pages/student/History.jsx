// src/pages/student/History.jsx
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { attemptApi } from '../../api';
import { PageLoader } from '../../components/ui';
import clsx from 'clsx';

export default function History() {
  const [attempts, setAttempts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [filter, setFilter] = useState('all'); // all, completed, in-progress

  useEffect(() => {
    loadHistory();
  }, [page]);

  const loadHistory = async () => {
    try {
      const response = await attemptApi.getHistory({ page, size: 20 });
      let data = response.data.data.content || [];
      
      // Filter based on status
      if (filter === 'completed') {
        data = data.filter((a) => a.status === 'COMPLETED');
      } else if (filter === 'in-progress') {
        data = data.filter((a) => a.status === 'IN_PROGRESS');
      }
      
      setAttempts(data);
    } catch (error) {
      console.error('Failed to load history:', error);
    } finally {
      setLoading(false);
    }
  };

  // Reload when filter changes
  useEffect(() => {
    setLoading(true);
    loadHistory();
  }, [filter]);

  if (loading) return <PageLoader />;

  const getScoreColor = (percentage) => {
    if (percentage >= 80) return 'text-green-600';
    if (percentage >= 60) return 'text-yellow-600';
    if (percentage >= 40) return 'text-orange-600';
    return 'text-red-600';
  };

  const getStatusBadge = (status) => {
    if (status === 'COMPLETED') {
      return { bg: 'bg-green-100', text: 'text-green-700', label: '✅ Completed' };
    }
    return { bg: 'bg-yellow-100', text: 'text-yellow-700', label: '⏳ In Progress' };
  };

  return (
    <div className="min-h-screen bg-white">
      <div className="max-w-6xl mx-auto px-3 sm:px-4 py-4 sm:py-8">
        {/* Header */}
        <div className="flex flex-wrap items-center justify-between gap-4 mb-6">
          <div>
            <h1 className="text-2xl sm:text-3xl font-bold text-gray-800">📚 Quiz History</h1>
            <p className="text-sm text-gray-500 mt-1">Track your quiz performance</p>
          </div>
          <Link
            to="/quizzes"
            className="bg-gradient-to-r from-blue-600 to-blue-700 text-white px-4 sm:px-6 py-2 sm:py-3 rounded-xl hover:shadow-lg hover:scale-105 transition-all duration-200 text-sm sm:text-base font-medium whitespace-nowrap"
          >
            + New Quiz
          </Link>
        </div>

        {/* Stats Cards */}
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 sm:gap-4 mb-6">
          <div className="bg-gray-50 rounded-xl p-3 sm:p-4 border border-gray-200">
            <div className="text-xs text-gray-500">Total Attempts</div>
            <div className="text-xl sm:text-2xl font-bold text-gray-800">{attempts.length}</div>
          </div>
          <div className="bg-gray-50 rounded-xl p-3 sm:p-4 border border-gray-200">
            <div className="text-xs text-gray-500">Completed</div>
            <div className="text-xl sm:text-2xl font-bold text-green-600">
              {attempts.filter(a => a.status === 'COMPLETED').length}
            </div>
          </div>
          <div className="bg-gray-50 rounded-xl p-3 sm:p-4 border border-gray-200">
            <div className="text-xs text-gray-500">In Progress</div>
            <div className="text-xl sm:text-2xl font-bold text-yellow-600">
              {attempts.filter(a => a.status === 'IN_PROGRESS').length}
            </div>
          </div>
          <div className="bg-gray-50 rounded-xl p-3 sm:p-4 border border-gray-200">
            <div className="text-xs text-gray-500">Avg Score</div>
            <div className="text-xl sm:text-2xl font-bold text-blue-600">
              {attempts.length > 0 
                ? Math.round(attempts.reduce((acc, a) => acc + (a.percentage || 0), 0) / attempts.length)
                : 0}%
            </div>
          </div>
        </div>

        {/* Filter Tabs */}
        <div className="flex flex-wrap gap-2 mb-6">
          <button
            onClick={() => setFilter('all')}
            className={clsx(
              "px-4 py-2 rounded-xl text-sm font-medium transition-all",
              filter === 'all'
                ? "bg-blue-600 text-white shadow-md"
                : "bg-gray-100 text-gray-600 hover:bg-gray-200"
            )}
          >
            All
          </button>
          <button
            onClick={() => setFilter('completed')}
            className={clsx(
              "px-4 py-2 rounded-xl text-sm font-medium transition-all",
              filter === 'completed'
                ? "bg-green-600 text-white shadow-md"
                : "bg-gray-100 text-gray-600 hover:bg-gray-200"
            )}
          >
            ✅ Completed
          </button>
          <button
            onClick={() => setFilter('in-progress')}
            className={clsx(
              "px-4 py-2 rounded-xl text-sm font-medium transition-all",
              filter === 'in-progress'
                ? "bg-yellow-600 text-white shadow-md"
                : "bg-gray-100 text-gray-600 hover:bg-gray-200"
            )}
          >
            ⏳ In Progress
          </button>
        </div>

        {/* Attempts List */}
        {attempts.length === 0 ? (
          <div className="bg-gray-50 rounded-2xl p-8 sm:p-12 text-center border border-gray-200">
            <div className="text-6xl mb-4">📭</div>
            <h3 className="text-xl font-semibold text-gray-800 mb-2">No quizzes yet</h3>
            <p className="text-gray-500 mb-4">Start your first quiz and track your progress!</p>
            <Link
              to="/quizzes"
              className="inline-block bg-gradient-to-r from-blue-600 to-blue-700 text-white px-6 py-3 rounded-xl hover:shadow-lg hover:scale-105 transition-all duration-200 font-medium"
            >
              Browse Quizzes
            </Link>
          </div>
        ) : (
          <div className="space-y-3 sm:space-y-4">
            {attempts.map((attempt) => (
              <AttemptCard key={attempt.attemptId} attempt={attempt} />
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

function AttemptCard({ attempt }) {
  const statusBadge = attempt.status === 'COMPLETED' 
    ? { bg: 'bg-green-100', text: 'text-green-700', label: '✅ Completed' }
    : { bg: 'bg-yellow-100', text: 'text-yellow-700', label: '⏳ In Progress' };

  const getScoreColor = (percentage) => {
    if (!percentage) return 'text-gray-500';
    if (percentage >= 80) return 'text-green-600';
    if (percentage >= 60) return 'text-yellow-600';
    if (percentage >= 40) return 'text-orange-600';
    return 'text-red-600';
  };

  const getScoreEmoji = (percentage) => {
    if (!percentage) return '📝';
    if (percentage >= 80) return '🌟';
    if (percentage >= 60) return '👍';
    if (percentage >= 40) return '📖';
    return '📚';
  };

  return (
    <div className="bg-white rounded-xl sm:rounded-2xl p-4 sm:p-6 border border-gray-200 hover:shadow-lg transition-all duration-200 hover:border-blue-300">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div className="flex-1 min-w-0">
          <div className="flex flex-wrap items-center gap-2 sm:gap-3 mb-1">
            <h3 className="text-base sm:text-lg font-semibold text-gray-800 truncate">
              {attempt.quizTitle}
            </h3>
            <span className={clsx(
              "px-2 py-0.5 sm:px-3 sm:py-1 rounded-full text-[10px] sm:text-xs font-medium",
              statusBadge.bg,
              statusBadge.text
            )}>
              {statusBadge.label}
            </span>
          </div>
          
          <div className="flex flex-wrap items-center gap-3 sm:gap-4 text-xs sm:text-sm">
            <span className="text-gray-500">
              📅 {new Date(attempt.startTime).toLocaleDateString()}
            </span>
            <span className="text-gray-500">
              ⏱️ {attempt.durationMinutes || 0}m
            </span>
            {attempt.status === 'COMPLETED' && (
              <>
                <span className="text-gray-500">
                  ✅ {attempt.correctAnswers || 0}/{attempt.totalQuestions || 0} correct
                </span>
                <span className={clsx(
                  "font-semibold",
                  getScoreColor(attempt.percentage)
                )}>
                  {getScoreEmoji(attempt.percentage)} {attempt.percentage?.toFixed(0) || 0}%
                </span>
              </>
            )}
          </div>
        </div>
 {/* for demo pruposes only */}
        <div className="flex items-center gap-2 sm:gap-3">
          {attempt.status === 'IN_PROGRESS' ? (
            <Link
              to={`/quiz/${attempt.quizId}/attempt`}
              className="bg-gradient-to-r from-yellow-500 to-yellow-600 text-white px-4 sm:px-6 py-2 sm:py-2.5 rounded-xl hover:shadow-lg hover:scale-105 transition-all duration-200 text-xs sm:text-sm font-medium whitespace-nowrap"
            >
              Continue →
            </Link>
          ) : (
            <Link
              to={`/result/${attempt.attemptId}`}
              className="bg-gradient-to-r from-blue-600 to-blue-700 text-white px-4 sm:px-6 py-2 sm:py-2.5 rounded-xl hover:shadow-lg hover:scale-105 transition-all duration-200 text-xs sm:text-sm font-medium whitespace-nowrap"
            >
              View Result →
            </Link>
          )}
        </div>
      </div>

      {/* Progress Bar for Completed */}
      {attempt.status === 'COMPLETED' && (
        <div className="mt-3">
          <div className="w-full h-1.5 bg-gray-100 rounded-full overflow-hidden">
            <div
              className="h-full bg-gradient-to-r from-blue-500 to-purple-500 rounded-full transition-all duration-500"
              style={{ width: `${Math.min(attempt.percentage || 0, 100)}%` }}
            />
          </div>
        </div>
      )}
    </div>
  );
}