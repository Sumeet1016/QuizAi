import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import { quizApi } from "../../api/index.js";

// ── Async Thunks ─────────────────────────────────────────

export const fetchQuizzes = createAsyncThunk(
  "quiz/fetchAll",
  async (params, { rejectWithValue }) => {
    try {
      const res = await quizApi.getAll(params);
      return res.data.data;
    } catch (err) {
      return rejectWithValue(
        err.response?.data?.message || "Failed to load quizzes",
      );
    }
  },
);

export const fetchMockTests = createAsyncThunk(
  "quiz/fetchMocks",
  async (_, { rejectWithValue }) => {
    try {
      const res = await quizApi.getMockTests();
      return res.data.data;
    } catch (err) {
      return rejectWithValue(err.response?.data?.message);
    }
  },
);

// ── Slice ─────────────────────────────────────────

const quizSlice = createSlice({
  name: "quiz",
  initialState: {
    quizzes: [],
    mockTests: [],
    pagination: { page: 0, size: 10, totalElements: 0, totalPages: 0 },
    loading: false,
    error: null,
    filters: { subjectId: null, type: null, search: "" },
  },
  reducers: {
    setFilters(state, action) {
      state.filters = { ...state.filters, ...action.payload };
    },
    clearFilters(state) {
      state.filters = { subjectId: null, type: null, search: "" };
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchQuizzes.pending, (s) => {
        s.loading = true;
        s.error = null;
      })
      .addCase(fetchQuizzes.fulfilled, (s, { payload }) => {
        s.loading = false;
        s.quizzes = payload.content;
        s.pagination = {
          page: payload.page,
          size: payload.size,
          totalElements: payload.totalElements,
          totalPages: payload.totalPages,
        };
      })
      .addCase(fetchQuizzes.rejected, (s, { payload }) => {
        s.loading = false;
        s.error = payload;
      })
      .addCase(fetchMockTests.fulfilled, (s, { payload }) => {
        s.mockTests = payload;
      });
  },
});

export const { setFilters, clearFilters } = quizSlice.actions;
export default quizSlice.reducer;
