import { useEffect, useCallback, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import {
  startAttempt,
  submitAttempt,
  setAnswer,
  setCurrentIdx,
  clearAttempt,
} from "../../store/slices/attemptSlice";
import { useTimer } from '../../hooks/index.js';
import { PageLoader, ConfirmDialog } from '../../components/ui/index.jsx';
import { formatTime } from '../../utils/formatters.js';
import clsx from 'clsx';
import toast from 'react-hot-toast';

export default function QuizAttempt() {
  const { id: quizId }  = useParams();
  const dispatch        = useDispatch();
  const navigate        = useNavigate();
  const [showConfirm, setShowConfirm] = useState(false);

  const { quizData, attemptId, answers, currentIdx, loading, submitting } =
    useSelector(s => s.attempt);

  // ── Start attempt on mount ────────────────────────────────────────────
  useEffect(() => {
    dispatch(clearAttempt());
    dispatch(startAttempt(quizId));
    return () => {}; // don't clear on unmount — allow tab navigation
  }, [quizId, dispatch]);

  // ── Auto-submit when timer expires ────────────────────────────────────
  const handleExpire = useCallback(() => {
    toast('⏰ Time is up! Submitting automatically…', { icon: '⏱️' });
    handleSubmit(true);
  }, [attemptId, answers]);

  const durationSeconds = (quizData?.durationMinutes ?? 60) * 60;
  const timer = useTimer(durationSeconds, handleExpire);

  // Start timer once quiz loads
  useEffect(() => {
    if (quizData && !timer.isRunning) timer.start();
  }, [quizData]);

  const handleSubmit = useCallback(async (forced = false) => {
    if (!attemptId) return;
    timer.pause();

    const answerList = Object.entries(answers).map(([qId, a]) => ({
      questionId:       Number(qId),
      selectedOptionId: a.selectedOptionId,
      timeSpentSeconds: a.timeSpentSeconds ?? 0,
    }));

    const result = await dispatch(submitAttempt({ attemptId, answers: answerList }));
    if (submitAttempt.fulfilled.match(result)) {
      navigate(`/result/${attemptId}`, { replace: true });
    }
  }, [attemptId, answers, dispatch, navigate, timer]);

  const questions = quizData?.questions ?? [];
  const current   = questions[currentIdx];

  if (loading) return <PageLoader />;
  if (!quizData) return (
    <div className="text-center py-20 text-slate-500">Failed to load quiz. <span className="text-primary-600 cursor-pointer" onClick={() => navigate(-1)}>Go back</span></div>
  );

  const answeredCount  = Object.keys(answers).length;
  const skippedCount   = questions.length - answeredCount;

  // ── Timer colour ──────────────────────────────────────────────────────
  const timerColor = timer.urgency === 'danger'
    ? 'text-red-500 bg-red-50 dark:bg-red-900/20'
    : timer.urgency === 'warning'
    ? 'text-amber-500 bg-amber-50 dark:bg-amber-900/20'
    : 'text-emerald-600 bg-emerald-50 dark:bg-emerald-900/20';

  return (
    <div className="space-y-4">
      {/* ── Top bar ──────────────────────────────────────────────────── */}
      <div className="card p-4 flex items-center justify-between gap-4">
        <div>
          <h2 className="font-bold text-slate-900 dark:text-slate-100 text-sm leading-tight">
            {quizData.quizTitle}
          </h2>
          <p className="text-xs text-slate-400 mt-0.5">
            {questions.length} questions · +{quizData.marksPerQuestion} / -{quizData.negativeMarking}
          </p>
        </div>

        {/* Progress bar */}
        <div className="flex-1 max-w-xs hidden sm:block">
          <div className="flex justify-between text-xs text-slate-400 mb-1">
            <span>{answeredCount} answered</span>
            <span>{skippedCount} pending</span>
          </div>
          <div className="h-2 rounded-full bg-slate-200 dark:bg-slate-700">
            <div className="h-full rounded-full bg-primary-600 transition-all duration-300"
              style={{ width: `${(answeredCount / questions.length) * 100}%` }} />
          </div>
        </div>

        {/* Timer */}
        <div className={clsx('flex items-center gap-2 px-4 py-2 rounded-xl font-black text-lg tabular-nums', timerColor)}>
          ⏱ {timer.formatted}
        </div>

        <button onClick={() => setShowConfirm(true)} className="btn-danger text-sm py-2 px-4">
          Submit
        </button>
      </div>

      {/* ── Main content ─────────────────────────────────────────────── */}
      <div className="grid grid-cols-1 lg:grid-cols-[1fr_220px] gap-4">

        {/* Question panel */}
        <div className="card p-6">
          {/* Question header */}
          <div className="flex items-start justify-between mb-5">
            <div className="flex items-center gap-3">
              <div className="w-8 h-8 rounded-xl bg-primary-100 dark:bg-primary-900/30 text-primary-700 dark:text-primary-400 font-black text-sm flex items-center justify-center">
                {currentIdx + 1}
              </div>
              <div>
                <span className="text-xs text-slate-400 font-medium">Question {currentIdx + 1} of {questions.length}</span>
              </div>
            </div>
            <div className="flex items-center gap-2">
              <span className={clsx('badge', {
                'badge-easy':   current?.difficulty === 'EASY',
                'badge-medium': current?.difficulty === 'MEDIUM',
                'badge-hard':   current?.difficulty === 'HARD',
              })}>{current?.difficulty}</span>
              <span className="badge bg-slate-100 text-slate-600 dark:bg-slate-700 dark:text-slate-300">+{current?.marks ?? 4} marks</span>
            </div>
          </div>

          {/* Question text */}
          <p className="text-slate-800 dark:text-slate-100 text-base leading-relaxed font-medium mb-6">
            {current?.content}
          </p>

          {/* Options */}
          <div className="space-y-3">
            {current?.options?.map((opt) => {
              const isSelected = answers[current.questionId]?.selectedOptionId === opt.id;
              return (
                <button
                  key={opt.id}
                  onClick={() => dispatch(setAnswer({
                    questionId:       current.questionId,
                    selectedOptionId: opt.id,
                    timeSpentSeconds: 0,
                  }))}
                  className={clsx(
                    'w-full flex items-center gap-4 px-4 py-3.5 rounded-xl border-2 text-sm text-left transition-all duration-150 font-medium',
                    isSelected
                      ? 'border-primary-500 bg-primary-50 dark:bg-primary-900/20 text-primary-700 dark:text-primary-300'
                      : 'border-slate-200 dark:border-slate-600 bg-white dark:bg-slate-800 hover:border-primary-300 hover:bg-primary-50/50 dark:hover:bg-primary-900/10 text-slate-700 dark:text-slate-300'
                  )}
                >
                  <span className={clsx(
                    'w-7 h-7 rounded-lg flex items-center justify-center text-xs font-black shrink-0 transition-colors',
                    isSelected ? 'bg-primary-600 text-white' : 'bg-slate-100 dark:bg-slate-700 text-slate-500 dark:text-slate-400'
                  )}>{opt.optionLabel}</span>
                  {opt.optionText}
                </button>
              );
            })}
          </div>

          {/* Clear selection */}
          {answers[current?.questionId] && (
            <button
              onClick={() => {
                const updated = { ...answers };
                delete updated[current.questionId];
                dispatch(setAnswer({ questionId: current.questionId, selectedOptionId: null }));
              }}
              className="mt-3 text-xs text-slate-400 hover:text-red-500 transition-colors"
            >✕ Clear selection</button>
          )}

          {/* Navigation */}
          <div className="flex justify-between mt-8 pt-5 border-t border-slate-100 dark:border-slate-700">
            <button
              onClick={() => dispatch(setCurrentIdx(currentIdx - 1))}
              disabled={currentIdx === 0}
              className="btn-secondary py-2 px-5 text-sm disabled:opacity-40"
            >← Previous</button>

            {currentIdx < questions.length - 1 ? (
              <button
                onClick={() => dispatch(setCurrentIdx(currentIdx + 1))}
                className="btn-primary py-2 px-5 text-sm"
              >Next →</button>
            ) : (
              <button onClick={() => setShowConfirm(true)} className="btn-primary py-2 px-5 text-sm bg-emerald-600 hover:opacity-90">
                ✓ Finish Quiz
              </button>
            )}
          </div>
        </div>

        {/* Question palette */}
        <div className="card p-4 h-fit sticky top-4">
          <p className="text-xs font-bold text-slate-500 dark:text-slate-400 uppercase tracking-wide mb-3">
            Question Palette
          </p>
          <div className="grid grid-cols-5 gap-1.5 mb-4">
            {questions.map((q, i) => {
              const isAnswered = !!answers[q.questionId];
              const isCurrent  = i === currentIdx;
              return (
                <button
                  key={q.questionId}
                  onClick={() => dispatch(setCurrentIdx(i))}
                  className={clsx(
                    'aspect-square rounded-lg text-xs font-bold transition-all border-2',
                    isCurrent
                      ? 'border-primary-600 bg-primary-600 text-white scale-110'
                      : isAnswered
                      ? 'border-emerald-400 bg-emerald-50 dark:bg-emerald-900/20 text-emerald-700 dark:text-emerald-400'
                      : 'border-slate-200 dark:border-slate-600 text-slate-400 dark:text-slate-500 hover:border-primary-300'
                  )}
                >{i + 1}</button>
              );
            })}
          </div>

          {/* Legend */}
          <div className="space-y-1.5 text-xs">
            {[
              ['bg-primary-600', 'Current'],
              ['bg-emerald-50 dark:bg-emerald-900/20 border border-emerald-400', 'Answered'],
              ['bg-white dark:bg-slate-800 border border-slate-200 dark:border-slate-600', 'Not visited'],
            ].map(([cls, label]) => (
              <div key={label} className="flex items-center gap-2 text-slate-500">
                <div className={clsx('w-4 h-4 rounded', cls)} />
                <span>{label}</span>
              </div>
            ))}
          </div>

          {/* Summary counts */}
          <div className="mt-4 pt-3 border-t border-slate-100 dark:border-slate-700 space-y-1 text-xs">
            <div className="flex justify-between text-slate-600 dark:text-slate-300">
              <span>Answered</span><span className="font-bold text-emerald-600">{answeredCount}</span>
            </div>
            <div className="flex justify-between text-slate-600 dark:text-slate-300">
              <span>Not answered</span><span className="font-bold text-slate-500">{skippedCount}</span>
            </div>
            <div className="flex justify-between text-slate-600 dark:text-slate-300">
              <span>Total</span><span className="font-bold">{questions.length}</span>
            </div>
          </div>
        </div>
      </div>

      {/* ── Confirm submit dialog ─────────────────────────────────────── */}
      <ConfirmDialog
        open={showConfirm}
        title="Submit Quiz?"
        message={`You've answered ${answeredCount} of ${questions.length} questions. ${skippedCount > 0 ? `${skippedCount} question(s) will be marked as skipped.` : 'All questions answered!'} Are you sure you want to submit?`}
        confirmLabel={submitting ? 'Submitting…' : 'Yes, Submit'}
        onConfirm={() => { setShowConfirm(false); handleSubmit(); }}
        onCancel={() => setShowConfirm(false)}
      />
    </div>
  );
}
