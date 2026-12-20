import axios from 'axios';
import { clearSession, getStoredToken } from '../utils/authStorage';
import { DEFAULT_API_BASE_URL, UNAUTHORIZED_EVENT } from '../utils/constants';

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || DEFAULT_API_BASE_URL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
});

apiClient.interceptors.request.use(
  (config) => {
    const token = getStoredToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error?.response?.status;
    const url = error?.config?.url || '';

    // A bad email/password on the login form must stay on the form.
    // Every other 401 means the saved session is no longer valid.
    if (status === 401 && !url.includes('/auth/login')) {
      clearSession();
      window.dispatchEvent(
        new CustomEvent(UNAUTHORIZED_EVENT, {
          detail: { message: 'Your session expired. Please log in again.' }
        })
      );
    }

    return Promise.reject(error);
  }
);

export default apiClient;
