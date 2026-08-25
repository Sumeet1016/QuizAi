import { useEffect, useState, useCallback, useRef } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';

import {
  startAttempt,
  submitAttempt,
  clearAttempt,
} from '../../store/slices/attemptSlice';

import { PageLoader } from '../../components/ui';
import { formatTime } from '../../utils/formatters';
import { toast } from 'react-toastify';

export default function QuizAttempt() {
  // IMPORTANT:
  // App.jsx uses path="quiz/:id"
  // Therefore React Router gives us "id", not "quizId".
  const { id: quizId } = useParams();

  const navigate = useNavigate();
  const dispatch = useDispatch();

  const {
    currentAttempt,
    loading,
    error,
    submitting,
    submitted,
  } = useSelector((state) => state.attempt);

  const [answers, setAnswers] = useState({});
  const [timeLeft, setTimeLeft] = useState(null);
  const [hasStarted, setHasStarted] = useState(false);

  // Prevent duplicate API call
  const initializedQuiz = useRef(null);

  // Prevent duplicate submit
  const submitCalled = useRef(false);

  // ============================================================
  // START ATTEMPT
  // ============================================================

  useEffect(() => {
    if (!quizId) {
      console.error('QuizAttempt: quizId is missing');
      return;
    }

    // Prevent duplicate request
    if (initializedQuiz.current === quizId) {
      return;
    }

    initializedQuiz.current = quizId;

    const initQuiz = async () => {
      try {
        console.log(
          'Starting quiz attempt for quizId:',
          quizId
        );

        const result = await dispatch(
          startAttempt(Number(quizId))
        ).unwrap();

        console.log(
          'START ATTEMPT RESPONSE:',
          result
        );

        if (!result) {
          throw new Error(
            'Backend returned empty attempt data'
          );
        }

        setHasStarted(true);

        // Backend returns durationMinutes
        if (result.durationMinutes != null) {
          setTimeLeft(
            Number(result.durationMinutes) * 60
          );
        }

        // Fallback if backend uses duration
        else if (result.duration != null) {
          setTimeLeft(
            Number(result.duration) * 60
          );
        }

        else {
          console.warn(
            'No duration returned by backend'
          );
        }

      } catch (err) {
        console.error(
          'Failed to start quiz:',
          err
        );

        const message =
          typeof err === 'string'
            ? err
            : err?.message ||
              'Failed to start quiz';

        toast.error(message);

        // Allow retry
        initializedQuiz.current = null;
      }
    };

    initQuiz();

    /*
      IMPORTANT:

      Do NOT call clearAttempt() here.

      React StrictMode can execute the effect cleanup
      during development and clearing the attempt here
      can erase the newly created attempt.
    */
  }, [quizId, dispatch]);

  // ============================================================
  // TIMER
  // ============================================================

  useEffect(() => {
    if (
      !hasStarted ||
      timeLeft === null ||
      timeLeft <= 0
    ) {
      return;
    }

    const timer = setInterval(() => {
      setTimeLeft((previous) => {
        if (previous === null) {
          return null;
        }

        if (previous <= 1) {
          clearInterval(timer);

          // Automatically submit when time expires
          handleSubmit(true);

          return 0;
        }

        return previous - 1;
      });
    }, 1000);

    return () => {
      clearInterval(timer);
    };
  }, [hasStarted, timeLeft]);

  // ============================================================
  // SELECT ANSWER
  // ============================================================

  const handleAnswerSelect = useCallback(
    (questionId, optionId) => {
      setAnswers((previous) => ({
        ...previous,
        [questionId]: optionId,
      }));
    },
    []
  );

  // ============================================================
  // SUBMIT QUIZ
  // ============================================================

  const handleSubmit = useCallback(
    async (isTimeout = false) => {
      if (submitCalled.current) {
        return;
      }

      if (submitting || submitted) {
        return;
      }

      if (!currentAttempt) {
        toast.error(
          'No active attempt found.'
        );

        console.error(
          'currentAttempt is null'
        );

        return;
      }

      const attemptId =
        currentAttempt.attemptId;

      if (!attemptId) {
        toast.error(
          'Attempt ID is missing.'
        );

        console.error(
          'Invalid attempt:',
          currentAttempt
        );

        return;
      }

      const questions =
        currentAttempt.questions || [];

      const totalQuestions =
        questions.length;

      const answeredCount =
        Object.keys(answers).length;

      // Ask confirmation if not all questions answered
      if (
        !isTimeout &&
        answeredCount < totalQuestions
      ) {
        const confirmed = window.confirm(
          `You've answered ${answeredCount}/${totalQuestions} questions.\n\nDo you want to submit anyway?`
        );

        if (!confirmed) {
          return;
        }
      }

      // Convert answers into backend format
      const answerList = Object.entries(
        answers
      ).map(
        ([questionId, optionId]) => ({
          questionId: Number(questionId),

          selectedOptionId:
            optionId !== null &&
            optionId !== undefined
              ? Number(optionId)
              : null,
        })
      );

      console.log(
        'Submitting attempt:',
        {
          attemptId,
          answers: answerList,
        }
      );

      submitCalled.current = true;

      try {
        const result = await dispatch(
          submitAttempt({
            attemptId,
            answers: answerList,
          })
        ).unwrap();

        console.log(
          'SUBMIT RESPONSE:',
          result
        );

        toast.success(
          isTimeout
            ? 'Time is up! Quiz submitted.'
            : 'Quiz submitted successfully!'
        );

        navigate(
          `/result/${attemptId}`
        );

      } catch (err) {
        console.error(
          'Submit failed:',
          err
        );

        const message =
          typeof err === 'string'
            ? err
            : err?.message ||
              'Failed to submit quiz';

        toast.error(message);

        // Allow another submission attempt
        submitCalled.current = false;
      }
    },
    [
      currentAttempt,
      answers,
      submitting,
      submitted,
      dispatch,
      navigate,
    ]
  );

  // ============================================================
  // LOADING
  // ============================================================

  if (loading) {
    return <PageLoader />;
  }

  // ============================================================
  // ERROR
  // ============================================================

  if (error && !currentAttempt) {
    return (
      <div className="max-w-xl mx-auto p-6">
        <div className="card p-6 text-center">

          <h2 className="text-xl font-bold text-red-600 mb-3">
            Unable to Start Quiz
          </h2>

          <p className="text-slate-600 mb-5">
            {error}
          </p>

          <div className="flex justify-center gap-3">

            <button
              onClick={() => {
                initializedQuiz.current = null;
                window.location.reload();
              }}
              className="btn-primary"
            >
              Try Again
            </button>

            <Link
              to="/quizzes"
              className="btn-secondary"
            >
              Back to Quizzes
            </Link>

          </div>
        </div>
      </div>
    );
  }

  // ============================================================
  // NO ACTIVE ATTEMPT
  // ============================================================

  if (!currentAttempt) {
    return (
      <div className="max-w-xl mx-auto p-6">

        <div className="card p-6 text-center">

          <h2 className="text-xl font-bold mb-3">
            No Active Attempt
          </h2>

          <p className="text-slate-500 mb-5">
            The quiz attempt could not be created.
          </p>

          <Link
            to="/quizzes"
            className="btn-primary inline-block"
          >
            Browse Quizzes
          </Link>

        </div>

      </div>
    );
  }

  // ============================================================
  // QUESTIONS
  // ============================================================

  const questions =
    Array.isArray(currentAttempt.questions)
      ? currentAttempt.questions
      : [];

  const totalQuestions =
    questions.length;

  const answeredCount =
    Object.keys(answers).length;

  const progress =
    totalQuestions > 0
      ? Math.round(
          (answeredCount /
            totalQuestions) *
            100
        )
      : 0;

  // ============================================================
  // QUIZ PAGE
  // ============================================================

  return (
    <div className="max-w-4xl mx-auto p-4">

      {/* ======================================================
          HEADER
      ====================================================== */}

      <div className="card p-4 mb-6">

        <div className="flex flex-wrap justify-between items-center gap-4">

          <div>

            <h1 className="text-xl font-bold">
              {currentAttempt.quizTitle ||
                'Quiz'}
            </h1>

            <p className="text-sm text-slate-500">
              Answered {answeredCount} of{' '}
              {totalQuestions}
            </p>

          </div>

          <div className="flex items-center gap-6">

            {/* TIMER */}

            {timeLeft !== null && (
              <div className="text-sm">

                <span className="text-slate-500">
                  Time Left:{' '}
                </span>

                <span
                  className={`font-bold ${
                    timeLeft < 60
                      ? 'text-red-600'
                      : 'text-primary-600'
                  }`}
                >
                  {formatTime(timeLeft)}
                </span>

              </div>
            )}

            {/* PROGRESS */}

            <div className="text-sm">

              <span className="text-slate-500">
                Progress:{' '}
              </span>

              <span className="font-bold">
                {progress}%
              </span>

            </div>

          </div>

        </div>

        {/* PROGRESS BAR */}

        <div className="w-full h-2 bg-slate-200 rounded-full mt-3">

          <div
            className="h-full bg-primary-600 rounded-full transition-all duration-300"
            style={{
              width: `${progress}%`,
            }}
          />

        </div>

      </div>

      {/* ======================================================
          NO QUESTIONS
      ====================================================== */}

      {totalQuestions === 0 && (
        <div className="card p-6 text-center">

          <h2 className="text-lg font-semibold mb-2">
            No Questions Found
          </h2>

          <p className="text-slate-500 mb-4">
            The attempt was created, but
            no questions were returned
            by the backend.
          </p>

          <p className="text-xs text-slate-400">
            Check the browser console for
            the START ATTEMPT RESPONSE.
          </p>

        </div>
      )}

      {/* ======================================================
          QUESTIONS
      ====================================================== */}

      {questions.map(
        (question, index) => (
          <QuestionCard
            key={question.id}
            question={question}
            index={index}
            selectedOption={
              answers[question.id] ?? null
            }
            onSelect={
              handleAnswerSelect
            }
          />
        )
      )}

      {/* ======================================================
          BUTTONS
      ====================================================== */}

      {totalQuestions > 0 && (
        <div className="mt-8 flex justify-end gap-3">

          <button
            onClick={() => {

              const confirmed =
                window.confirm(
                  'Are you sure you want to quit this quiz? Your progress may be lost.'
                );

              if (confirmed) {

                dispatch(
                  clearAttempt()
                );

                navigate('/quizzes');
              }

            }}
            className="btn-secondary"
          >
            Quit Quiz
          </button>

          <button
            onClick={() =>
              handleSubmit(false)
            }
            disabled={
              submitting ||
              submitted
            }
            className="btn-primary px-8 py-3 disabled:opacity-50"
          >
            {submitting
              ? 'Submitting...'
              : submitted
              ? '✓ Submitted'
              : 'Submit Quiz'}
          </button>

        </div>
      )}

    </div>
  );
}


// ================================================================
// QUESTION CARD
// ================================================================

function QuestionCard({
  question,
  index,
  selectedOption,
  onSelect,
}) {

  const options =
    Array.isArray(question.options)
      ? question.options
      : [];

  return (
    <div className="card mb-4 p-4">

      <h3 className="font-semibold mb-3">

        <span className="text-primary-600 mr-2">
          Q{index + 1}.
        </span>

        {question.content}

      </h3>

      <div className="space-y-2">

        {options.map((option) => {

          const isSelected =
            Number(selectedOption) ===
            Number(option.id);

          return (
            <label
              key={option.id}
              className={`flex items-center gap-3 p-3 rounded-lg border cursor-pointer transition ${
                isSelected
                  ? 'border-primary-500 bg-primary-50'
                  : 'border-slate-200 hover:border-slate-300'
              }`}
            >

              <input
                type="radio"
                name={`question-${question.id}`}
                value={option.id}
                checked={isSelected}
                onChange={() =>
                  onSelect(
                    question.id,
                    option.id
                  )
                }
                className="w-4 h-4 accent-primary-600"
              />

              <span>

                <span className="font-medium mr-1">
                  {option.optionLabel}.
                </span>

                {option.optionText}

              </span>

            </label>
          );
        })}

      </div>

    </div>
  );
}