import { configureStore } from '@reduxjs/toolkit';
import authReducer         from './slices/authSlice.js';
import quizReducer         from './slices/quizSlice.js';
import attemptReducer      from './slices/attemptSlice.js';
import uiReducer           from './slices/uiSlice.js';

export const store = configureStore({
  reducer: {
    auth:    authReducer,
    quiz:    quizReducer,
    attempt: attemptReducer,
    ui:      uiReducer,
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware({
      serializableCheck: {
        // ignore non-serializable values in these action paths
        ignoredActions: ['attempt/setAttemptData'],
      },
    }),
  devTools: import.meta.env.DEV,
});
