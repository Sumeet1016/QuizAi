import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import { attemptApi } from "../../api/index.js";
import toast from "react-hot-toast";

// async thunks
export const startAttempt = createAsyncThunk(
  "attempt/start",
  async (quizId, { rejectWithValue }) => {
    try {
      const res = await attemptApi.start(quizId);
      return res.data.data;
    } catch (err) {
      const msg = err.response?.data?.message || "Failed to start quiz";
      toast.error(msg);
      return rejectWithValue(msg);
    }
  },
);

export const submitAttempt = createAsyncThunk(
  "attempt/submit",
  async ({ attemptId, answers }, { rejectWithValue }) => {
    try {
      const res = await attemptApi.submit(attemptId, answers);
      return res.data.data;
    } catch (err) {
      const msg = err.response?.data?.message || "Failed to submit quiz";
      toast.error(msg);
      return rejectWithValue(msg);
    }
  },
);

// slice
const attemptSlice = createSlice({
  name: "attempt",
  initialState: {
    attemptId: null,
    quizData: null,
    answers: {},
    currentIdx: 0,
    startedAt: null,
    result: null,
    loading: false,
    submitting: false,
    error: null,
  },
  reducers: {
    setAnswer(state, action) {
      const { questionId, selectedOptionId, timeSpentSeconds } = action.payload;
      state.answers[questionId] = { selectedOptionId, timeSpentSeconds };
    },
    setCurrentIdx(state, action) {
      state.currentIdx = action.payload;
    },
    clearAttempt(state) {
      state.attemptId = null;
      state.quizData = null;
      state.answers = {};
      state.currentIdx = 0;
      state.startedAt = null;
      state.result = null;
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(startAttempt.pending, (s) => {
        s.loading = true;
        s.error = null;
      })
      .addCase(startAttempt.fulfilled, (s, { payload }) => {
        s.loading = false;
        s.attemptId = payload.attemptId;
        s.quizData = payload;
        s.answers = {};
        s.currentIdx = 0;
        s.startedAt = payload.startedAt;
      })
      .addCase(startAttempt.rejected, (s, { payload }) => {
        s.loading = false;
        s.error = payload;
      })
      .addCase(submitAttempt.pending, (s) => {
        s.submitting = true;
      })
      .addCase(submitAttempt.fulfilled, (s, { payload }) => {
        s.submitting = false;
        s.result = payload;
      })
      .addCase(submitAttempt.rejected, (s, { payload }) => {
        s.submitting = false;
        s.error = payload;
      });
  },
});

export const { setAnswer, setCurrentIdx, clearAttempt } = attemptSlice.actions;
export default attemptSlice.reducer;
