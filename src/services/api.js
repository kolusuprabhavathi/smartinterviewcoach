import axios from 'axios';

const API_URL = 'http://localhost:3001/api';

const api = axios.create({
    baseURL: API_URL,
    headers: {
        'Content-Type': 'application/json',
    },
});

// Add token to requests
api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token');
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

// Auth APIs
export const register = (userData) => api.post('/auth/register', userData);
export const login = (userData) => api.post('/auth/login', userData);

// Interview APIs
export const startInterview = (data) => api.post('/interviews/start', data);

// ✅ FIXED: submitAnswer - Note the backticks for template literal
export const submitAnswer = (interviewId, data) => 
    api.post(`/interviews/${interviewId}/answer`, data);

export const completeInterview = (interviewId) => 
    api.post(`/interviews/${interviewId}/complete`);

export const getUserInterviews = () => api.get('/interviews/user');
export const getInterview = (id) => api.get(`/interviews/${id}`);

export default api;