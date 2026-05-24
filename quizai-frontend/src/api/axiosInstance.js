import axios from 'axios';
import { TOKEN_KEY, API_BASE_URL } from '../utils/constants.js';

/**
 * Configured Axios instance.
 * - Automatically attaches Bearer token from localStorage
 * - On 401 response, clears auth and redirects to /login
 */
const axiosInstance = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30000, // 30s (AI generation can be slow)
  headers: {
    'Content-Type': 'application/json',
  },
});

// ── Request interceptor: attach token ─────────────────────────────────────
axiosInstance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem(TOKEN_KEY);
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// ── Response interceptor: handle 401 globally ────────────────────────────
axiosInstance.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Token expired or invalid — clear storage and redirect
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem('quizai_user');
      // Only redirect if not already on login page
      if (!window.location.pathname.includes('/login')) {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default axiosInstance;
