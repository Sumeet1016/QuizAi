import {
  createSlice,
  createAsyncThunk,
} from '@reduxjs/toolkit';

import { attemptApi } from '../../api';

// ================================================================
// INITIAL STATE
// ================================================================

const initialState = {
  currentAttempt: null,
  loading: false,
  error: null,
  submitting: false,
  submitted: false,
};

// ================================================================
// START ATTEMPT
// ================================================================

export const startAttempt =
  createAsyncThunk(
    'attempt/start',
    async (
      quizId,
      { rejectWithValue }
    ) => {

      try {

        console.log(
          'API: starting attempt for quiz:',
          quizId
        );

        const response =
          await attemptApi.start(
            quizId
          );

        console.log(
          'API START RESPONSE:',
          response.data
        );

        if (!response.data) {
          return rejectWithValue(
            'Backend returned an empty response.'
          );
        }

        return response.data.data;

      } catch (error) {

        console.error(
          'START ATTEMPT API ERROR:',
          error.response?.data ||
            error
        );

        return rejectWithValue(
          error.response?.data?.message ||
          error.response?.data?.error ||
          error.message ||
          'Failed to start quiz'
        );
      }
    }
  );

// ================================================================
// SUBMIT ATTEMPT
// ================================================================

export const submitAttempt =
  createAsyncThunk(
    'attempt/submit',
    async (
      {
        attemptId,
        answers,
      },
      { rejectWithValue }
    ) => {

      try {

        console.log(
          'API: submitting attempt:',
          {
            attemptId,
            answers,
          }
        );

        const response =
          await attemptApi.submit(
            attemptId,
            answers
          );

        console.log(
          'API SUBMIT RESPONSE:',
          response.data
        );

        return response.data.data;

      } catch (error) {

        console.error(
          'SUBMIT ATTEMPT API ERROR:',
          error.response?.data ||
            error
        );

        return rejectWithValue(
          error.response?.data?.message ||
          error.response?.data?.error ||
          error.message ||
          'Failed to submit quiz'
        );
      }
    }
  );

// ================================================================
// GET RESULT
// ================================================================

export const getResult =
  createAsyncThunk(
    'attempt/result',
    async (
      attemptId,
      { rejectWithValue }
    ) => {

      try {

        const response =
          await attemptApi.getResult(
            attemptId
          );

        return response.data.data;

      } catch (error) {

        return rejectWithValue(
          error.response?.data?.message ||
          error.response?.data?.error ||
          error.message ||
          'Failed to get result'
        );
      }
    }
  );

// ================================================================
// SLICE
// ================================================================

const attemptSlice =
  createSlice({

    name: 'attempt',

    initialState,

    reducers: {

      clearAttempt: (state) => {

        state.currentAttempt = null;
        state.loading = false;
        state.error = null;
        state.submitting = false;
        state.submitted = false;

      },

      resetSubmitState: (state) => {

        state.submitting = false;
        state.submitted = false;

      },

    },

    extraReducers: (builder) => {

      builder

        // ========================================================
        // START ATTEMPT
        // ========================================================

        .addCase(
          startAttempt.pending,
          (state) => {

            state.loading = true;
            state.error = null;
            state.currentAttempt = null;
            state.submitted = false;

          }
        )

        .addCase(
          startAttempt.fulfilled,
          (state, action) => {

            state.loading = false;
            state.error = null;
            state.currentAttempt =
              action.payload;

          }
        )

        .addCase(
          startAttempt.rejected,
          (state, action) => {

            state.loading = false;
            state.currentAttempt = null;

            state.error =
              action.payload ||
              'Failed to start quiz';

          }
        )

        // ========================================================
        // SUBMIT ATTEMPT
        // ========================================================

        .addCase(
          submitAttempt.pending,
          (state) => {

            state.submitting = true;
            state.error = null;

          }
        )

        .addCase(
          submitAttempt.fulfilled,
          (state, action) => {

            state.submitting = false;
            state.submitted = true;
            state.error = null;

            state.currentAttempt =
              action.payload;

          }
        )

        .addCase(
          submitAttempt.rejected,
          (state, action) => {

            state.submitting = false;
            state.submitted = false;

            state.error =
              action.payload ||
              'Failed to submit quiz';

          }
        );

    },

  });

export const {
  clearAttempt,
  resetSubmitState,
} = attemptSlice.actions;

export default attemptSlice.reducer;