// History.jsx - Fixed
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { attemptApi } from '../../api';
import { PageLoader } from '../../components/ui';


export default function History() {
  const [attempts, setAttempts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);

  useEffect(() => {
    loadHistory();
  }, [page]);

  const loadHistory = async () => {
    try {
      const response = await attemptApi.getHistory({ page, size: 10 });
      // ⭐ FILTER: Only show COMPLETED attempts (optional)
      const completedAttempts = response.data.data.content.filter(
        (a) => a.status === 'COMPLETED'
      );
      setAttempts(completedAttempts);
    } catch (error) {
      console.error('Failed to load history:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <PageLoader />;

  return (
    <div className="max-w-4xl mx-auto p-4">
      <h1 className="text-2xl font-bold mb-6">Quiz History</h1>
      
      {attempts.length === 0 ? (
        <div className="text-center text-slate-500 py-10">
          No completed quizzes yet. <Link to="/quizzes" className="text-primary-600">Start one now</Link>
        </div>
      ) : (
        <div className="space-y-4">
          {attempts.map((attempt) => (
            <AttemptCard key={attempt.attemptId} attempt={attempt} />
          ))}
        </div>
      )}
    </div>
  );
}

function AttemptCard({ attempt }) {
  const statusColor = attempt.status === 'COMPLETED' 
    ? 'text-emerald-600' 
    : 'text-amber-600';

  return (
    <div className="card p-4 hover:shadow-md transition">
      <div className="flex justify-between items-start">
        <div>
          <h3 className="font-semibold text-lg">{attempt.quizTitle}</h3>
          <div className="flex gap-4 text-sm text-slate-500 mt-1">
            <span>Score: {attempt.score?.toFixed(0) || 0}</span>
            <span>Percentage: {attempt.percentage?.toFixed(0) || 0}%</span>
            <span className={statusColor}>{attempt.status}</span>
          </div>
        </div>
        <Link
          to={`/result/${attempt.attemptId}`}
          className="btn-secondary text-sm"
        >
          View Result
        </Link>
      </div>
    </div>
  );
}