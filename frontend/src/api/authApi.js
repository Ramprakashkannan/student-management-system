import apiClient from './axiosClient';

export const authApi = {
  login: (credentials) => apiClient.post('/auth/login', credentials).then((response) => response.data),
  me: () => apiClient.get('/auth/me').then((response) => response.data),
  logout: () => apiClient.post('/auth/logout').then((response) => response.data),
  changePassword: (payload) => apiClient.post('/auth/change-password', payload).then((response) => response.data)
};
