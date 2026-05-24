import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { authApi } from '../../api/index.js';
import { TOKEN_KEY, REFRESH_TOKEN_KEY, USER_KEY } from '../../utils/constants.js';
import toast from 'react-hot-toast';

// ── Async thunks ──────────────────────────────────────────────────────────

export const loginUser = createAsyncThunk(
  'auth/login',
  async (credentials, { rejectWithValue }) => {
    try {
      const res = await authApi.login(credentials);
      return res.data.data; // { token, refreshToken, expiresIn, user }
    } catch (err) {
      return rejectWithValue(
        err.response?.data?.message || 'Login failed. Please try again.'
      );
    }
  }
);

export const registerUser = createAsyncThunk(
  'auth/register',
  async (userData, { rejectWithValue }) => {
    try {
      const res = await authApi.register(userData);
      return res.data.data;
    } catch (err) {
      return rejectWithValue(
        err.response?.data?.message || 'Registration failed.'
      );
    }
  }
);

export const fetchCurrentUser = createAsyncThunk(
  'auth/me',
  async (_, { rejectWithValue }) => {
    try {
      const res = await authApi.me();
      return res.data.data;
    } catch (err) {
      return rejectWithValue(err.response?.data?.message);
    }
  }
);

// ── Initial state ─────────────────────────────────────────────────────────
const storedUser = localStorage.getItem(USER_KEY);

const initialState = {
  user:          storedUser ? JSON.parse(storedUser) : null,
  token:         localStorage.getItem(TOKEN_KEY) || null,
  isAuthenticated: !!localStorage.getItem(TOKEN_KEY),
  loading:       false,
  error:         null,
};

// ── Slice ─────────────────────────────────────────────────────────────────
const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    logout(state) {
      state.user          = null;
      state.token         = null;
      state.isAuthenticated = false;
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(REFRESH_TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
      toast.success('Logged out successfully');
    },
    clearError(state) {
      state.error = null;
    },
    updateUser(state, action) {
      state.user = { ...state.user, ...action.payload };
      localStorage.setItem(USER_KEY, JSON.stringify(state.user));
    },
  },
  extraReducers: (builder) => {
    // ── Login ──────────────────────────────────────────────────────────
    builder
      .addCase(loginUser.pending, (state) => {
        state.loading = true;
        state.error   = null;
      })
      .addCase(loginUser.fulfilled, (state, { payload }) => {
        state.loading         = false;
        state.token           = payload.token;
        state.user            = payload.user;
        state.isAuthenticated = true;
        localStorage.setItem(TOKEN_KEY,        payload.token);
        localStorage.setItem(REFRESH_TOKEN_KEY, payload.refreshToken);
        localStorage.setItem(USER_KEY,         JSON.stringify(payload.user));
        toast.success(`Welcome back, ${payload.user.name}! 👋`);
      })
      .addCase(loginUser.rejected, (state, { payload }) => {
        state.loading = false;
        state.error   = payload;
        toast.error(payload || 'Login failed');
      });

    // ── Register ───────────────────────────────────────────────────────
    builder
      .addCase(registerUser.pending,  (state) => { state.loading = true; state.error = null; })
      .addCase(registerUser.fulfilled, (state) => { state.loading = false; })
      .addCase(registerUser.rejected,  (state, { payload }) => {
        state.loading = false;
        state.error   = payload;
        toast.error(payload || 'Registration failed');
      });

    // ── Fetch current user ─────────────────────────────────────────────
    builder
      .addCase(fetchCurrentUser.fulfilled, (state, { payload }) => {
        state.user = payload;
        localStorage.setItem(USER_KEY, JSON.stringify(payload));
      })
      .addCase(fetchCurrentUser.rejected, (state) => {
        // Token invalid — clear everything
        state.user            = null;
        state.token           = null;
        state.isAuthenticated = false;
        localStorage.clear();
      });
  },
});

export const { logout, clearError, updateUser } = authSlice.actions;
export default authSlice.reducer;

// ── Selectors ─────────────────────────────────────────────────────────────
export const selectUser           = (state) => state.auth.user;
export const selectToken          = (state) => state.auth.token;
export const selectIsAuthenticated= (state) => state.auth.isAuthenticated;
export const selectAuthLoading    = (state) => state.auth.loading;
export const selectAuthError      = (state) => state.auth.error;
export const selectIsAdmin        = (state) =>
  ['ADMIN', 'SUPER_ADMIN'].includes(state.auth.user?.role);
