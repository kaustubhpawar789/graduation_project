import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
  timeout: 60000,
  headers: { 'Content-Type': 'application/json' }
});

export const reviewApi = {
  ingestReviews: (data) => api.post('/reviews/ingest', data),
  runAnalysis: (data) => api.post('/reviews/analyze', data),
  getReports: () => api.get('/reviews/reports'),
  getReport: (id) => api.get(`/reviews/reports/${id}`),
  runDemoWorkflow: () => api.post('/reviews/workflow/demo'),
};

export const discoveryApi = {
  getRecommendations: (userId) => api.get(`/discover/recommendations/${userId}`),
  sendChatMessage: (data) => api.post('/discover/chat', data),
  acceptRecommendation: (recId) => api.post(`/discover/accept/${recId}`),
};

export const researchApi = {
  getInterviews: () => api.get('/research/interviews'),
  getInterview: (id) => api.get(`/research/interviews/${id}`),
  getValidationMatrix: () => api.get('/research/validation-matrix'),
  addInterview: (data) => api.post('/research/interviews', data),
};
