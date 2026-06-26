import api from './axiosInstance.js';

// ══════════════════════════════════════════════════════════════════════════
//  authApi.js
// ══════════════════════════════════════════════════════════════════════════
export const authApi = {
  register:           (data)    => api.post('/auth/register', data),
  login:              (data)    => api.post('/auth/login', data),
  verifyEmail:        (token)   => api.get(`/auth/verify-email?token=${token}`),
  forgotPassword:     (email)   => api.post('/auth/forgot-password', { email }),
  resetPassword:      (data)    => api.post('/auth/reset-password', data),
  resendVerification: (email)   => api.post(`/auth/resend-verification?email=${email}`),
  me:                 ()        => api.get('/auth/me'),
};

// ══════════════════════════════════════════════════════════════════════════
//  quizApi.js
// ══════════════════════════════════════════════════════════════════════════
export const quizApi = {
  getAll: (params) =>
    api.get('/quizzes', { params }),     // { subjectId, type, search, page, size }

  getById: (id) =>
    api.get(`/quizzes/${id}`),

  getMockTests: () =>
    api.get('/quizzes/mock'),

  create: (data) =>
    api.post('/quizzes', data),

  togglePublish: (id) =>
    api.put(`/quizzes/${id}/publish`),

  delete: (id) =>
    api.delete(`/quizzes/${id}`),
};

// ══════════════════════════════════════════════════════════════════════════
//  attemptApi.js
// ══════════════════════════════════════════════════════════════════════════
export const attemptApi = {
  start: (quizId) =>
    api.post(`/attempts/start/${quizId}`),

  submit: (attemptId, answers) =>
    api.post(`/attempts/${attemptId}/submit`, { attemptId, answers }),

  getResult: (attemptId) =>
    api.get(`/attempts/${attemptId}/result`),

  getHistory: (params) =>
    api.get('/attempts/history', { params }),   // { page, size }
};

// ══════════════════════════════════════════════════════════════════════════
//  aiApi.js
// ══════════════════════════════════════════════════════════════════════════
export const aiApi = {
  generate: (data) =>
    api.post('/ai/generate', data),              // saves to DB

  preview: (data) =>
    api.post('/ai/preview', data),               // preview only
};

// ══════════════════════════════════════════════════════════════════════════
//  analyticsApi.js
// ══════════════════════════════════════════════════════════════════════════
export const analyticsApi = {
  dashboard:   () => api.get('/analytics/dashboard'),
  leaderboard: () => api.get('/leaderboard'),
  quizLeader:  (quizId) => api.get(`/leaderboard/quiz/${quizId}`),
};

// ══════════════════════════════════════════════════════════════════════════
//  subjectApi.js
// ══════════════════════════════════════════════════════════════════════════
export const subjectsApi = {
  getAll: () => api.get("/subjects"),
  getChapters: (subjectId) => api.get(`/subjects/${subjectId}/chapters`),
};

// ══════════════════════════════════════════════════════════════════════════
//  questionApi.js
// ══════════════════════════════════════════════════════════════════════════
export const questionApi = {
  getAll: (params) => api.get('/questions', { params }),
  getById: (id)    => api.get(`/questions/${id}`),
  create:  (data)  => api.post('/questions', data),
  delete:  (id)    => api.delete(`/questions/${id}`),
};

// ══════════════════════════════════════════════════════════════════════════
//  bookmarkApi.js
// ══════════════════════════════════════════════════════════════════════════
export const bookmarkApi = {
  getAll:      ()           => api.get('/bookmarks'),
  toggle:      (questionId) => api.post(`/bookmarks/${questionId}`),
  checkStatus: (questionId) => api.get(`/bookmarks/${questionId}/status`),
};

// ══════════════════════════════════════════════════════════════════════════
//  notificationApi.js
// ══════════════════════════════════════════════════════════════════════════
export const notificationApi = {
  getAll:       (params) => api.get('/notifications', { params }),
  unreadCount:  ()       => api.get('/notifications/unread-count'),
  markAllRead:  ()       => api.put('/notifications/mark-all-read'),
  markRead:     (id)     => api.put(`/notifications/${id}/read`),
};

// ══════════════════════════════════════════════════════════════════════════
//  adminApi.js
// ══════════════════════════════════════════════════════════════════════════
export const adminApi = {
  getUsers:    (params) => api.get('/admin/users', { params }),
  getUser:     (id)     => api.get(`/admin/users/${id}`),
  banUser:     (id)     => api.put(`/admin/users/${id}/ban`),
  unbanUser:   (id)     => api.put(`/admin/users/${id}/unban`),
  changeRole:  (id, role) => api.put(`/admin/users/${id}/role?role=${role}`),
  getAnalytics: ()      => api.get('/admin/analytics'),
};


// ══════════════════════════════════════════════════════════════════════════
//  teacherApi.js
// ══════════════════════════════════════════════════════════════════════════
export const teacherApi = {
  // Classrooms
  createClassroom: (data) => api.post('/teacher/classrooms', data),
  getClassrooms: () => api.get('/teacher/classrooms'),
  getClassroom: (id) => api.get(`/teacher/classrooms/${id}`),
  deactivateClassroom: (id) => api.delete(`/teacher/classrooms/${id}`),
  
  // Tests
  assignTest: (data) => api.post('/teacher/tests', data),
  getClassroomTests: (classroomId) => api.get(`/teacher/classrooms/${classroomId}/tests`),
  getTestSubmissions: (testId) => api.get(`/teacher/tests/${testId}/submissions`),
  
  // Leaderboard
  getClassroomLeaderboard: (classroomId) => api.get(`/teacher/classrooms/${classroomId}/leaderboard`),
  
  // Questions
  getMyQuestions: () => api.get('/teacher/questions'),
};

// ══════════════════════════════════════════════════════════════════════════
//  studentClassroomApi.js
// ══════════════════════════════════════════════════════════════════════════
export const studentClassroomApi = {
  joinClassroom: (joinCode) =>
    api.post("/student/classrooms/join", { joinCode }),
  getMyClassrooms: () => api.get("/student/classrooms"),
  getClassroomTests: (classroomId) =>
    api.get(`/student/classrooms/${classroomId}/tests`),
};

export const testSubmissionApi = {
  recordSubmission: (data) =>
    api.post("/student/test-submissions/record", data),
};
