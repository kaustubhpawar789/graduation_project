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
