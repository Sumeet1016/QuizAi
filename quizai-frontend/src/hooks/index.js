import { useSelector, useDispatch } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { useEffect, useRef, useState, useCallback } from 'react';
import { logout, selectUser, selectIsAuthenticated, selectIsAdmin } from '../store/slices/authSlice.js';
import { toggleDarkMode } from "../store/slices/uiSlice";
// ══════════════════════════════════════════════════════════════════════════
//  useAuth — access auth state and actions
// ══════════════════════════════════════════════════════════════════════════
export function useAuth() {
  const dispatch      = useDispatch();
  const navigate      = useNavigate();
  const user          = useSelector(selectUser);
  const isAuthenticated = useSelector(selectIsAuthenticated);
  const isAdmin       = useSelector(selectIsAdmin);

  const handleLogout = useCallback(() => {
    dispatch(logout());
    navigate('/login');
  }, [dispatch, navigate]);

  return { user, isAuthenticated, isAdmin, logout: handleLogout };
}

// ══════════════════════════════════════════════════════════════════════════
//  useTimer — countdown timer for quiz attempts
// ══════════════════════════════════════════════════════════════════════════
export function useTimer(initialSeconds, onExpire) {
  const [timeLeft, setTimeLeft] = useState(initialSeconds);
  const [isRunning, setIsRunning] = useState(false);
  const intervalRef = useRef(null);
  const onExpireRef = useRef(onExpire);

  // Keep onExpire ref fresh
  useEffect(() => { onExpireRef.current = onExpire; }, [onExpire]);

  useEffect(() => {
    if (!isRunning) return;

    intervalRef.current = setInterval(() => {
      setTimeLeft((prev) => {
        if (prev <= 1) {
          clearInterval(intervalRef.current);
          setIsRunning(false);
          onExpireRef.current?.();
          return 0;
        }
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(intervalRef.current);
  }, [isRunning]);

  // Format as MM:SS or HH:MM:SS
  const formatted = (() => {
    const h = Math.floor(timeLeft / 3600);
    const m = Math.floor((timeLeft % 3600) / 60);
    const s = timeLeft % 60;
    const pad = (n) => String(n).padStart(2, '0');
    return h > 0 ? `${pad(h)}:${pad(m)}:${pad(s)}` : `${pad(m)}:${pad(s)}`;
  })();

  // Colour: red if < 5 min, amber if < 10 min
  const urgency = timeLeft < 300 ? 'danger' : timeLeft < 600 ? 'warning' : 'normal';
  const pct     = initialSeconds > 0 ? (timeLeft / initialSeconds) * 100 : 0;

  return {
    timeLeft,
    formatted,
    urgency,
    pct,
    isRunning,
    start:  () => setIsRunning(true),
    pause:  () => setIsRunning(false),
    reset:  () => { setIsRunning(false); setTimeLeft(initialSeconds); },
  };
}

// ══════════════════════════════════════════════════════════════════════════
//  usePagination — client-side pagination helper
// ══════════════════════════════════════════════════════════════════════════
export function usePagination(initialPage = 0, initialSize = 10) {
  const [page, setPage] = useState(initialPage);
  const [size, setSize] = useState(initialSize);

  const goToPage   = useCallback((p)  => setPage(p), []);
  const nextPage   = useCallback(()   => setPage((p) => p + 1), []);
  const prevPage   = useCallback(()   => setPage((p) => Math.max(0, p - 1)), []);
  const changeSize = useCallback((s)  => { setSize(s); setPage(0); }, []);

  return { page, size, goToPage, nextPage, prevPage, changeSize };
}

// ══════════════════════════════════════════════════════════════════════════
//  useTheme — dark mode toggle
// ══════════════════════════════════════════════════════════════════════════
export function useTheme() {
  const dispatch = useDispatch();
  const darkMode = useSelector((s) => s.ui?.darkMode ?? false);

  // Apply dark class on mount
  useEffect(() => {
    document.documentElement.classList.toggle('dark', darkMode);
  }, [darkMode]);

  return { darkMode, toggle: () => dispatch(toggleDarkMode()) };
}

// ══════════════════════════════════════════════════════════════════════════
//  useDebounce — delay search input
// ══════════════════════════════════════════════════════════════════════════
export function useDebounce(value, delay = 400) {
  const [debounced, setDebounced] = useState(value);

  useEffect(() => {
    const handler = setTimeout(() => setDebounced(value), delay);
    return () => clearTimeout(handler);
  }, [value, delay]);

  return debounced;
}

// ══════════════════════════════════════════════════════════════════════════
//  useAsync — generic async state manager
// ══════════════════════════════════════════════════════════════════════════
export function useAsync() {
  const [state, setState] = useState({ data: null, loading: false, error: null });

  const run = useCallback(async (promise) => {
    setState({ data: null, loading: true, error: null });
    try {
      const data = await promise;
      setState({ data, loading: false, error: null });
      return data;
    } catch (err) {
      const msg = err.response?.data?.message || err.message || 'Something went wrong';
      setState({ data: null, loading: false, error: msg });
      throw err;
    }
  }, []);

  return { ...state, run };
}
