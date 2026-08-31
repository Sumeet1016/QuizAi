// ── API ───────────────────────────────────────────────────────────────────
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'https://quizai-ezha.onrender.com/apii';

// ── Local storage keys ────────────────────────────────────────────────────
export const TOKEN_KEY        = 'quizai_token';
export const REFRESH_TOKEN_KEY= 'quizai_refresh';
export const USER_KEY         = 'quizai_user';
export const THEME_KEY        = 'quizai_theme';

// ── Subjects ──────────────────────────────────────────────────────────────
export const SUBJECTS = [
  { id: 1, name: 'Physics',     icon: '⚛️', color: '#3B82F6', bg: '#EFF6FF' },
  { id: 2, name: 'Chemistry',   icon: '🧪', color: '#10B981', bg: '#ECFDF5' },
  { id: 3, name: 'Biology',     icon: '🔬', color: '#8B5CF6', bg: '#F5F3FF' },
  { id: 4, name: 'Mathematics', icon: '📐', color: '#F59E0B', bg: '#FFFBEB' },
];

// ── Difficulty options ────────────────────────────────────────────────────
export const DIFFICULTIES = ['EASY', 'MEDIUM', 'HARD'];

// ── Question types ────────────────────────────────────────────────────────
export const QUESTION_TYPES = [
  { value: 'MCQ',               label: 'Multiple Choice (MCQ)' },
  { value: 'TRUE_FALSE',        label: 'True / False' },
  { value: 'ASSERTION_REASON',  label: 'Assertion-Reason' },
  { value: 'FILL_BLANK',        label: 'Fill in the Blank' },
];

// ── Quiz types ────────────────────────────────────────────────────────────
export const QUIZ_TYPES = [
  { value: 'PRACTICE', label: 'Practice' },
  { value: 'CHAPTER',  label: 'Chapter Test' },
  { value: 'SUBJECT',  label: 'Subject Test' },
  { value: 'MOCK',     label: 'Full Mock Test' },
  { value: 'CUSTOM',   label: 'Custom' },
];

// ── Pagination ────────────────────────────────────────────────────────────
export const DEFAULT_PAGE_SIZE = 10;

// ── Roles ─────────────────────────────────────────────────────────────────
export const ROLES = { STUDENT: 'STUDENT', ADMIN: 'ADMIN', SUPER_ADMIN: 'SUPER_ADMIN' };

// ── Grade colours ─────────────────────────────────────────────────────────
export const GRADE_COLORS = {
  'A+': 'text-emerald-600 bg-emerald-50',
  'A':  'text-emerald-500 bg-emerald-50',
  'B':  'text-blue-500    bg-blue-50',
  'C':  'text-amber-500   bg-amber-50',
  'D':  'text-orange-500  bg-orange-50',
  'F':  'text-red-500     bg-red-50',
};
