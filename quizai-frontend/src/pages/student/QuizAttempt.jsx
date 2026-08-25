// src/pages/student/QuizAttempt.jsx
import { useEffect, useState, useCallback, useRef } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { startAttempt, submitAttempt, clearAttempt } from '../../store/slices/attemptSlice';
import { PageLoader } from '../../components/ui';
import { formatTime } from '../../utils/formatters';
import { toast } from 'react-toastify';
import clsx from 'clsx';

export default function QuizAttempt() {
  const { id: quizId } = useParams();
  const navigate = useNavigate();
  const dispatch = useDispatch();

  const { currentAttempt, loading, submitting, submitted } = useSelector(
    (state) => state.attempt
  );

  const [answers, setAnswers] = useState({});
  const [timeLeft, setTimeLeft] = useState(null);
  const [hasStarted, setHasStarted] = useState(false);
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState(0);
  const [showPalette, setShowPalette] = useState(false);
  const startCalled = useRef(false);
  const submitCalled = useRef(false);

  // ─── START ATTEMPT ──────────────────────────────────────────────────
  useEffect(() => {
    if (!quizId || startCalled.current) return;
    startCalled.current = true;

    const initQuiz = async () => {
      try {
        const result = await dispatch(startAttempt(Number(quizId))).unwrap();
        setHasStarted(true);
        if (result.durationMinutes) {
          setTimeLeft(result.durationMinutes * 60);
        }
      } catch (err) {
        toast.error(err || 'Failed to start quiz');
        navigate('/quizzes');
      }
    };

    initQuiz();

    return () => {
      dispatch(clearAttempt());
    };
  }, [quizId, dispatch, navigate]);

  // ─── TIMER ──────────────────────────────────────────────────────────
  useEffect(() => {
    if (!hasStarted || timeLeft === null) return;

    const timer = setInterval(() => {
      setTimeLeft((prev) => {
        if (prev <= 1) {
          clearInterval(timer);
          handleSubmit(true);
          return 0;
        }
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(timer);
  }, [hasStarted, timeLeft]);

  // ─── HANDLE ANSWER SELECTION (with clear on click same option) ──
  const handleAnswerSelect = useCallback((questionId, optionId) => {
    setAnswers((prev) => {
      // If same option clicked, deselect it (clear answer)
      if (prev[questionId] === optionId) {
        const newAnswers = { ...prev };
        delete newAnswers[questionId];
        return newAnswers;
      }
      // Otherwise select the new option
      return {
        ...prev,
        [questionId]: optionId,
      };
    });
  }, []);

  // ─── CLEAR ANSWER ──────────────────────────────────────────────────
  const clearAnswer = useCallback((questionId) => {
    setAnswers((prev) => {
      const newAnswers = { ...prev };
      delete newAnswers[questionId];
      return newAnswers;
    });
    toast.info('Answer cleared');
  }, []);

  // ─── HANDLE SUBMIT ──────────────────────────────────────────────────
  const handleSubmit = useCallback(async (isTimeout = false) => {
    if (submitCalled.current || submitting || submitted) return;

    const attemptId = currentAttempt?.attemptId;
    if (!attemptId) {
      toast.error('No active attempt found');
      return;
    }

    const totalQuestions = currentAttempt?.questions?.length || 0;
    const answeredCount = Object.keys(answers).length;

    if (!isTimeout && answeredCount < totalQuestions) {
      const confirmSubmit = window.confirm(
        `You've answered ${answeredCount}/${totalQuestions} questions. Submit anyway?`
      );
      if (!confirmSubmit) return;
    }

    const answerList = Object.entries(answers).map(([questionId, optionId]) => ({
      questionId: parseInt(questionId),
      selectedOptionId: optionId ? parseInt(optionId) : null,
    }));

    submitCalled.current = true;

    try {
      await dispatch(submitAttempt({ attemptId, answers: answerList })).unwrap();
      toast.success('Quiz submitted successfully!');
      navigate(`/result/${attemptId}`);
    } catch (err) {
      toast.error(err || 'Failed to submit quiz');
      submitCalled.current = false;
    }
  }, [currentAttempt, answers, submitting, submitted, dispatch, navigate]);

  // ─── LOADING ──────────────────────────────────────────────────────
  if (loading) return <PageLoader />;

  if (!currentAttempt) {
    return (
      <div className="text-center py-20">
        <p className="text-slate-500">No active attempt found.</p>
        <Link to="/quizzes" className="inline-block mt-4 px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700">
          Browse Quizzes
        </Link>
      </div>
    );
  }

  const questions = currentAttempt.questions || [];
  const totalQuestions = questions.length;
  const answeredCount = Object.keys(answers).length;
  const currentQuestion = questions[currentQuestionIndex] || {};
  const hasCurrentAnswer = answers[currentQuestion.id] !== undefined;

  // Mobile Palette Modal
  const PaletteModal = () => (
    <div className="fixed inset-0 z-50 bg-white/95 backdrop-blur-sm animate-fadeIn p-4 overflow-y-auto">
      <div className="flex justify-between items-center mb-6">
        <h3 className="font-bold text-gray-800 text-lg">QUESTION PALETTE</h3>
        <button 
          onClick={() => setShowPalette(false)}
          className="text-gray-500 hover:text-gray-700 p-2"
        >
          <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      </div>

      <div className="grid grid-cols-5 gap-3 mb-6">
        {questions.map((q, idx) => {
          const isAnswered = answers[q.id];
          const isCurrent = currentQuestionIndex === idx;
          return (
            <button
              key={q.id}
              onClick={() => {
                setCurrentQuestionIndex(idx);
                setShowPalette(false);
              }}
              className={clsx(
                "w-full aspect-square rounded-xl text-sm font-bold transition-all",
                isCurrent && "bg-gradient-to-r from-blue-600 to-blue-700 text-white shadow-lg ring-2 ring-blue-300",
                isAnswered && !isCurrent && "bg-green-100 text-green-700",
                !isAnswered && !isCurrent && "bg-gray-100 text-gray-600"
              )}
            >
              {idx + 1}
            </button>
          );
        })}
      </div>

      <div className="space-y-2 text-sm">
        <div className="flex items-center gap-3 p-2 rounded-lg bg-blue-50">
          <div className="w-3 h-3 bg-blue-600 rounded-full ring-2 ring-blue-300"></div>
          <span className="text-gray-700 font-medium">Current</span>
        </div>
        <div className="flex items-center gap-3 p-2 rounded-lg bg-green-50">
          <div className="w-3 h-3 bg-green-400 rounded-full"></div>
          <span className="text-gray-700 font-medium">Answered</span>
        </div>
        <div className="flex items-center gap-3 p-2 rounded-lg bg-gray-50">
          <div className="w-3 h-3 bg-gray-300 rounded-full"></div>
          <span className="text-gray-700 font-medium">Not visited</span>
        </div>
      </div>

      <div className="mt-6 pt-6 border-t border-gray-200 grid grid-cols-2 gap-4">
        <div className="bg-gradient-to-br from-blue-50 to-blue-100 p-3 rounded-xl text-center">
          <div className="text-xs text-gray-500 font-medium">Answered</div>
          <div className="font-bold text-2xl text-blue-600">{answeredCount}</div>
        </div>
        <div className="bg-gradient-to-br from-red-50 to-red-100 p-3 rounded-xl text-center">
          <div className="text-xs text-gray-500 font-medium">Not answered</div>
          <div className="font-bold text-2xl text-red-500">{totalQuestions - answeredCount}</div>
        </div>
        <div className="col-span-2 bg-gradient-to-br from-purple-50 to-purple-100 p-3 rounded-xl text-center">
          <div className="text-xs text-gray-500 font-medium">Total</div>
          <div className="font-bold text-2xl text-purple-600">{totalQuestions}</div>
        </div>
      </div>

      <button
        onClick={() => handleSubmit(false)}
        disabled={submitting || submitted}
        className="w-full mt-6 bg-gradient-to-r from-green-500 to-green-600 text-white py-3 rounded-xl font-bold hover:shadow-lg hover:scale-105 transition-all duration-200 disabled:opacity-50 disabled:hover:scale-100"
      >
        {submitting ? 'Submitting...' : '📤 Submit Quiz'}
      </button>
    </div>
  );

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 via-white to-purple-50">
      <div className="max-w-6xl mx-auto px-3 sm:px-4 py-4 sm:py-6 md:py-8">
        {/* Header - Responsive */}
        <div className="bg-white rounded-2xl shadow-lg p-4 sm:p-6 mb-4 sm:mb-6 border border-blue-100">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div className="flex-1 min-w-0">
              <div className="flex flex-wrap items-center gap-2 mb-1">
                <span className="px-2 py-0.5 sm:px-3 sm:py-1 bg-blue-100 text-blue-700 rounded-full text-[10px] sm:text-xs font-semibold">
                  AI Quiz
                </span>
                <span className="px-2 py-0.5 sm:px-3 sm:py-1 bg-yellow-100 text-yellow-700 rounded-full text-[10px] sm:text-xs font-semibold">
                  {totalQuestions - answeredCount} pending
                </span>
              </div>
              <h1 className="text-base sm:text-xl md:text-2xl font-bold text-gray-800 truncate">
                {currentAttempt.quizTitle}
              </h1>
              <div className="text-[10px] sm:text-sm text-gray-500 mt-0.5">
                {new Date().toLocaleDateString()}, {new Date().toLocaleTimeString()}
              </div>
            </div>
            <div className="flex items-center gap-2 sm:gap-4">
              <div className="text-center bg-gradient-to-r from-blue-50 to-purple-50 px-3 sm:px-6 py-2 sm:py-3 rounded-xl">
                <div className="text-[8px] sm:text-xs text-gray-500 font-medium">Time Left</div>
                <div className={clsx(
                  'font-bold text-sm sm:text-2xl',
                  timeLeft < 60 ? 'text-red-600 animate-pulse' : 'text-blue-600'
                )}>
                  {formatTime(timeLeft)}
                </div>
              </div>
              <button
                onClick={() => {
                  if (currentQuestionIndex < totalQuestions - 1) {
                    setCurrentQuestionIndex(prev => prev + 1);
                  }
                }}
                disabled={submitting || submitted}
                className="bg-gradient-to-r from-blue-600 to-blue-700 text-white px-3 sm:px-8 py-2 sm:py-3 rounded-xl hover:shadow-lg hover:scale-105 transition-all duration-200 disabled:opacity-50 disabled:hover:scale-100 text-xs sm:text-sm font-semibold whitespace-nowrap"
              >
                {submitting ? '...' : submitted ? '✓' : 'Next →'}
              </button>
            </div>
          </div>

          {/* Progress Bar */}
          <div className="mt-3 sm:mt-4">
            <div className="flex justify-between text-[10px] sm:text-sm text-gray-500 mb-1">
              <span>Progress</span>
              <span className="font-medium text-blue-600">{Math.round((answeredCount / totalQuestions) * 100)}%</span>
            </div>
            <div className="w-full h-2 sm:h-2.5 bg-gray-100 rounded-full overflow-hidden">
              <div
                className="h-full bg-gradient-to-r from-blue-500 to-purple-500 rounded-full transition-all duration-500"
                style={{ width: `${(answeredCount / totalQuestions) * 100}%` }}
              />
            </div>
          </div>

          {/* Mobile Palette Button */}
          <div className="flex justify-between items-center mt-2 sm:hidden">
            <span className="text-xs text-gray-400">{answeredCount}/{totalQuestions} answered</span>
            <button
              onClick={() => setShowPalette(true)}
              className="text-blue-600 text-xs font-medium"
            >
              📋 Palette
            </button>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-4 gap-4 sm:gap-6">
          {/* Question Area */}
          <div className="lg:col-span-3">
            <div className="bg-white rounded-2xl shadow-lg p-4 sm:p-6 md:p-8 border border-blue-100">
              <div className="flex flex-wrap items-center justify-between gap-2 mb-4 sm:mb-6">
                <div className="flex flex-wrap items-center gap-2 sm:gap-3">
                  <span className="text-xs sm:text-sm font-medium text-gray-500">
                    Q{currentQuestionIndex + 1}/{totalQuestions}
                  </span>
                  <span className="w-px h-4 sm:h-6 bg-gray-200 hidden sm:block"></span>
                  <span className="px-2 py-0.5 sm:px-3 sm:py-1 bg-yellow-100 text-yellow-700 rounded-full text-[9px] sm:text-xs font-semibold">
                    MEDIUM
                  </span>
                  <span className="px-2 py-0.5 sm:px-3 sm:py-1 bg-green-100 text-green-700 rounded-full text-[9px] sm:text-xs font-semibold">
                    +4
                  </span>
                </div>
                <div className="flex items-center gap-2">
                  {hasCurrentAnswer && (
                    <button
                      onClick={() => clearAnswer(currentQuestion.id)}
                      className="text-xs text-red-600 hover:text-red-700 transition-colors px-2 py-1 rounded-lg bg-red-50 border border-red-200"
                    >
                      ✕ Clear
                    </button>
                  )}
                  <span className="text-xs text-gray-400 hidden sm:block">
                    {answeredCount} answered
                  </span>
                </div>
              </div>

              <div className="mb-4 sm:mb-8">
                <p className="text-base sm:text-lg md:text-xl font-semibold text-gray-800 leading-relaxed">
                  {currentQuestion.content}
                </p>
              </div>

              <div className="space-y-2 sm:space-y-3">
                {currentQuestion.options?.map((option, idx) => {
                  const isSelected = answers[currentQuestion.id] === option.id;
                  const labels = ['A', 'B', 'C', 'D'];
                  return (
                    <label
                      key={option.id}
                      className={clsx(
                        'flex items-center gap-3 sm:gap-4 p-3 sm:p-4 rounded-xl border-2 cursor-pointer transition-all duration-200 group',
                        isSelected
                          ? 'border-blue-500 bg-blue-50 shadow-md'
                          : 'border-gray-200 hover:border-blue-300 hover:bg-blue-50/50'
                      )}
                    >
                      <div className={clsx(
                        'flex items-center justify-center w-7 h-7 sm:w-8 sm:h-8 rounded-full font-bold text-xs sm:text-sm transition-all flex-shrink-0',
                        isSelected
                          ? 'bg-blue-600 text-white'
                          : 'bg-gray-100 text-gray-600 group-hover:bg-blue-100'
                      )}>
                        {labels[idx]}
                      </div>
                      <input
                        type="radio"
                        name={`question-${currentQuestion.id}`}
                        value={option.id}
                        checked={isSelected}
                        onChange={() => handleAnswerSelect(currentQuestion.id, option.id)}
                        className="hidden"
                      />
                      <span className="text-sm sm:text-base font-medium text-gray-700 flex-1">
                        {option.optionText}
                      </span>
                      {isSelected && (
                        <span className="ml-auto text-blue-600 flex-shrink-0">
                          <svg className="w-5 h-5 sm:w-6 sm:h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                          </svg>
                        </span>
                      )}
                    </label>
                  );
                })}
              </div>

              <div className="flex flex-col sm:flex-row justify-between gap-3 mt-6 pt-4 sm:pt-6 border-t border-gray-200">
                <button
                  onClick={() => setCurrentQuestionIndex(prev => Math.max(0, prev - 1))}
                  disabled={currentQuestionIndex === 0}
                  className={clsx(
                    "px-4 sm:px-6 py-2 sm:py-2.5 rounded-xl font-medium transition-all duration-200 text-sm sm:text-base",
                    currentQuestionIndex === 0
                      ? "bg-gray-100 text-gray-400 cursor-not-allowed"
                      : "bg-gray-100 text-gray-700 hover:bg-gray-200"
                  )}
                >
                  ← Previous
                </button>
                <button
                  onClick={() => {
                    if (currentQuestionIndex < totalQuestions - 1) {
                      setCurrentQuestionIndex(prev => prev + 1);
                    } else {
                      handleSubmit(false);
                    }
                  }}
                  className="px-4 sm:px-8 py-2 sm:py-2.5 bg-gradient-to-r from-blue-600 to-blue-700 text-white rounded-xl font-semibold hover:shadow-lg hover:scale-105 transition-all duration-200 text-sm sm:text-base"
                >
                  {currentQuestionIndex === totalQuestions - 1 ? 'Submit Quiz' : 'Next →'}
                </button>
              </div>
            </div>
          </div>

          {/* Question Palette - Desktop */}
          <div className="hidden lg:block">
            <div className="bg-white rounded-2xl shadow-lg p-6 border border-blue-100 sticky top-24">
              <h3 className="font-bold text-gray-800 mb-4 flex items-center gap-2">
                <span className="text-blue-600">📋</span>
                QUESTION PALETTE
              </h3>

              <div className="grid grid-cols-5 gap-2 mb-6">
                {questions.map((q, idx) => {
                  const isAnswered = answers[q.id];
                  const isCurrent = currentQuestionIndex === idx;
                  return (
                    <button
                      key={q.id}
                      onClick={() => setCurrentQuestionIndex(idx)}
                      className={clsx(
                        "w-full aspect-square rounded-xl text-sm font-bold transition-all duration-200 hover:scale-105",
                        isCurrent && "bg-gradient-to-r from-blue-600 to-blue-700 text-white shadow-lg ring-2 ring-blue-300",
                        isAnswered && !isCurrent && "bg-green-100 text-green-700 hover:bg-green-200",
                        !isAnswered && !isCurrent && "bg-gray-100 text-gray-600 hover:bg-gray-200"
                      )}
                    >
                      {idx + 1}
                    </button>
                  );
                })}
              </div>

              <div className="space-y-2 text-sm">
                <div className="flex items-center gap-3 p-2 rounded-lg bg-blue-50">
                  <div className="w-3 h-3 bg-blue-600 rounded-full ring-2 ring-blue-300"></div>
                  <span className="text-gray-700 font-medium">Current</span>
                </div>
                <div className="flex items-center gap-3 p-2 rounded-lg bg-green-50">
                  <div className="w-3 h-3 bg-green-400 rounded-full"></div>
                  <span className="text-gray-700 font-medium">Answered</span>
                </div>
                <div className="flex items-center gap-3 p-2 rounded-lg bg-gray-50">
                  <div className="w-3 h-3 bg-gray-300 rounded-full"></div>
                  <span className="text-gray-700 font-medium">Not visited</span>
                </div>
              </div>

              <div className="mt-6 pt-6 border-t border-gray-200 grid grid-cols-2 gap-4">
                <div className="bg-gradient-to-br from-blue-50 to-blue-100 p-3 rounded-xl text-center">
                  <div className="text-xs text-gray-500 font-medium">Answered</div>
                  <div className="font-bold text-2xl text-blue-600">{answeredCount}</div>
                </div>
                <div className="bg-gradient-to-br from-red-50 to-red-100 p-3 rounded-xl text-center">
                  <div className="text-xs text-gray-500 font-medium">Not answered</div>
                  <div className="font-bold text-2xl text-red-500">{totalQuestions - answeredCount}</div>
                </div>
                <div className="col-span-2 bg-gradient-to-br from-purple-50 to-purple-100 p-3 rounded-xl text-center">
                  <div className="text-xs text-gray-500 font-medium">Total</div>
                  <div className="font-bold text-2xl text-purple-600">{totalQuestions}</div>
                </div>
              </div>

              <button
                onClick={() => handleSubmit(false)}
                disabled={submitting || submitted}
                className="w-full mt-6 bg-gradient-to-r from-green-500 to-green-600 text-white py-3 rounded-xl font-bold hover:shadow-lg hover:scale-105 transition-all duration-200 disabled:opacity-50 disabled:hover:scale-100"
              >
                {submitting ? 'Submitting...' : '📤 Submit Quiz'}
              </button>
            </div>
          </div>
        </div>
      </div>

      {/* Mobile Palette Modal */}
      {showPalette && <PaletteModal />}
    </div>
  );
}