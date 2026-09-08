import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { attemptApi } from '../../api/index.js';
import { PageLoader, ScoreRing, DifficultyBadge } from '../../components/ui/index.jsx';
import { formatTime, toGrade, formatDate } from '../../utils/formatters.js';
import { GRADE_COLORS } from '../../utils/constants.js';
import clsx from 'clsx';

export default function QuizResult() {
  const { id: attemptId } = useParams();
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(true);
  const [reviewOpen, setReviewOpen] = useState(false);

  useEffect(() => {
    attemptApi.getResult(attemptId)
      .then(r => setResult(r.data.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, [attemptId]);

  if (loading) return <PageLoader />;
  if (!result)  return (
    <div className="text-center py-20 text-slate-500">Result not found. <Link to="/history" className="text-primary-600">View history</Link></div>
  );

  const grade = toGrade(result.percentage);
  const gradeColor = GRADE_COLORS[grade] ?? '';

  return (
    <div className="max-w-3xl mx-auto space-y-5 animate-slide-up px-4 sm:px-0">
      {/* ── Hero card ────────────────────────────────────────────────── */}
      <div className="card p-4 sm:p-8 text-center">
        <div className="flex items-center justify-center mb-5">
          <ScoreRing percentage={result.percentage} size={140} />
        </div>

        <h1 className="text-xl sm:text-2xl font-black text-slate-900 dark:text-slate-100 mb-1 px-2">
          {result.quizTitle}
        </h1>
        <p className="text-slate-400 text-sm">Submitted {formatDate(result.submittedAt)}</p>

        {/* Grade badge */}
        <div className={clsx('inline-flex items-center px-5 py-2 rounded-full font-black text-xl mt-3', gradeColor)}>
          Grade {grade}
        </div>

        {/* Score breakdown - MOBILE FIXED */}
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 sm:gap-4 mt-6">
          {[
            { label: 'Score',   value: `${result.score}/${result.totalMarks}`, color: 'text-slate-900 dark:text-white' },
            { label: 'Correct', value: result.correctCount, color: 'text-emerald-600' },
            { label: 'Wrong',   value: result.wrongCount,   color: 'text-red-500' },
            { label: 'Skipped', value: result.skippedCount, color: 'text-slate-400' },
          ].map(({ label, value, color }) => (
            <div key={label} className="bg-slate-50 dark:bg-slate-700/50 rounded-xl py-3 sm:py-4">
              <div className={clsx('text-xl sm:text-2xl font-black', color)}>{value}</div>
              <div className="text-[10px] sm:text-xs text-slate-400 mt-0.5 font-medium">{label}</div>
            </div>
          ))}
        </div>

        {/* Rank & time - MOBILE FIXED */}
        <div className="flex flex-wrap items-center justify-center gap-4 sm:gap-8 mt-5 pt-5 border-t border-slate-100 dark:border-slate-700 text-sm">
          <div className="flex items-center gap-1">
            <span className="text-slate-400 text-xs sm:text-sm">Rank </span>
            <span className="font-black text-primary-700 text-base sm:text-lg">#{result.rank}</span>
          </div>
          <div className="flex items-center gap-1">
            <span className="text-slate-400 text-xs sm:text-sm">Time </span>
            <span className="font-bold text-slate-700 dark:text-slate-200 text-sm sm:text-base">{formatTime(result.timeTakenSeconds)}</span>
          </div>
          <div className="flex items-center gap-1">
            <span className="text-slate-400 text-xs sm:text-sm">Status </span>
            <span className="font-bold text-slate-700 dark:text-slate-200 text-sm sm:text-base">{result.status}</span>
          </div>
        </div>

        {/* Actions - MOBILE FIXED */}
        <div className="flex flex-wrap justify-center gap-2 sm:gap-3 mt-6">
          <button
            onClick={() => setReviewOpen(!reviewOpen)}
            className="btn-secondary text-sm sm:text-base px-3 sm:px-4 py-2"
          >{reviewOpen ? 'Hide Review' : '🔍 Review Answers'}</button>
          <Link to="/quizzes" className="btn-primary text-sm sm:text-base px-3 sm:px-4 py-2">Take Another Quiz</Link>
          <Link to="/dashboard" className="btn-secondary text-sm sm:text-base px-3 sm:px-4 py-2">← Dashboard</Link>
        </div>
      </div>

      {/* ── Answer review ─────────────────────────────────────────────── */}
      {reviewOpen && result.answers?.length > 0 && (
        <div className="space-y-4">
          <h3 className="font-bold text-slate-800 dark:text-slate-100 text-lg px-2">Answer Review</h3>
          {result.answers.map((a, i) => {
            const isSkipped  = a.skipped;
            const isCorrect  = a.correct;
            const isWrong    = !isSkipped && !isCorrect;

            const borderColor = isCorrect ? 'border-emerald-400' : isWrong ? 'border-red-400' : 'border-slate-200 dark:border-slate-600';
            const headerBg    = isCorrect ? 'bg-emerald-50 dark:bg-emerald-900/20' : isWrong ? 'bg-red-50 dark:bg-red-900/20' : 'bg-slate-50 dark:bg-slate-700/30';

            return (
              <div key={i} className={clsx('card border-2 overflow-hidden', borderColor)}>
                {/* Status bar */}
                <div className={clsx('px-4 sm:px-5 py-2.5 flex flex-wrap items-center justify-between gap-2', headerBg)}>
                  <div className="flex items-center gap-3">
                    <span className="w-6 h-6 rounded-full bg-white/80 flex items-center justify-center text-xs font-bold text-slate-600 shrink-0">{i + 1}</span>
                    <span className="text-xs sm:text-sm font-semibold">
                      {isCorrect  && <span className="text-emerald-600">✓ Correct (+4)</span>}
                      {isWrong    && <span className="text-red-600">✗ Incorrect (-1)</span>}
                      {isSkipped  && <span className="text-slate-500">— Skipped</span>}
                    </span>
                  </div>
                </div>

                <div className="p-4 sm:p-5">
                  <p className="text-sm font-medium text-slate-800 dark:text-slate-100 leading-relaxed mb-4">
                    {a.questionContent}
                  </p>

                  {/* Options - MOBILE FIXED */}
                  <div className="grid grid-cols-1 gap-2 mb-4">
                    {a.options?.map((opt) => {
                      const isUserChoice = opt.id === a.selectedOptionId;
                      const isAnswer     = opt.id === a.correctOptionId;
                      return (
                        <div key={opt.id} className={clsx(
                          'flex items-center gap-2 sm:gap-3 px-3 py-2.5 rounded-xl border text-xs sm:text-sm',
                          isAnswer     ? 'border-emerald-400 bg-emerald-50 dark:bg-emerald-900/20 text-emerald-700 dark:text-emerald-300' :
                          isUserChoice ? 'border-red-400    bg-red-50    dark:bg-red-900/20    text-red-700    dark:text-red-300'     :
                                         'border-slate-200 dark:border-slate-600 text-slate-600 dark:text-slate-400'
                        )}>
                          <span className={clsx('w-6 h-6 rounded-md flex items-center justify-center text-xs font-bold shrink-0',
                            isAnswer ? 'bg-emerald-500 text-white' : isUserChoice ? 'bg-red-500 text-white' : 'bg-slate-100 dark:bg-slate-700 text-slate-500'
                          )}>{opt.optionLabel}</span>
                          <span className="font-medium break-words flex-1 text-left">{opt.optionText}</span>
                          {isAnswer && <span className="ml-auto text-[10px] sm:text-xs font-bold text-emerald-600 shrink-0">✓ Correct</span>}
                          {isUserChoice && !isAnswer && <span className="ml-auto text-[10px] sm:text-xs font-bold text-red-500 shrink-0">Your answer</span>}
                        </div>
                      );
                    })}
                  </div>

                  {/* Explanation */}
                  {a.explanation && (
                    <div className="bg-amber-50 dark:bg-amber-900/20 border border-amber-200 dark:border-amber-800 rounded-xl px-3 sm:px-4 py-2 sm:py-3">
                      <span className="text-xs font-bold text-amber-700 dark:text-amber-400">💡 Explanation: </span>
                      <span className="text-xs text-amber-800 dark:text-amber-300 break-words">{a.explanation}</span>
                    </div>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}