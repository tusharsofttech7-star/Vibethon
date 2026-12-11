import axios from 'axios';
import {
  clearAuthSession,
  getAccessToken,
  getRefreshToken,
  setAuthSession,
} from '../utils/authStorage';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

const AUTH_PUBLIC_PATHS = ['/api/auth/login', '/api/auth/refresh'];

const axiosClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 12000,
  headers: {
    'Content-Type': 'application/json',
    Accept: 'application/json',
  },
});

let isRefreshing = false;
let failedQueue = [];

function processQueue(error, newAccessToken = null) {
  failedQueue.forEach((pending) => {
    if (error) {
      pending.reject(error);
    } else {
      pending.resolve(newAccessToken);
    }
  });
  failedQueue = [];
}

function normalizeError(error) {
  if (error.response) {
    const payload = error.response.data || {};
    return {
      status: error.response.status,
      message: payload.message || `Request failed with status ${error.response.status}`,
      error: payload.error || error.response.statusText,
      validationErrors: payload.validationErrors || null,
      path: payload.path || error.config?.url,
      raw: payload,
      isNetworkError: false,
    };
  }

  return {
    status: 0,
    message: error.message || 'Unable to reach backend server',
    error: 'Network Error',
    validationErrors: null,
    path: error.config?.url,
    raw: null,
    isNetworkError: true,
  };
}

axiosClient.interceptors.request.use(
  (config) => {
    const url = config.url || '';
    const isAuthPublic = AUTH_PUBLIC_PATHS.some((path) => url.startsWith(path));
    if (!isAuthPublic) {
      const token = getAccessToken();
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }
    return config;
  },
  (error) => Promise.reject(error)
);

axiosClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;
    const status = error.response?.status;
    const url = originalRequest?.url || '';
    const isAuthPublic = AUTH_PUBLIC_PATHS.some((path) => url.startsWith(path));

    if (status === 401 && originalRequest && !originalRequest._retry && !isAuthPublic) {
      const refreshToken = getRefreshToken();
      if (!refreshToken) {
        clearAuthSession();
        return Promise.reject(normalizeError(error));
      }

      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          failedQueue.push({ resolve, reject });
        })
          .then((newToken) => {
            originalRequest.headers.Authorization = `Bearer ${newToken}`;
            return axiosClient(originalRequest);
          })
          .catch((queueErr) => Promise.reject(queueErr));
      }

      originalRequest._retry = true;
      isRefreshing = true;

      try {
        const refreshResponse = await axios.post(
          `${API_BASE_URL}/api/auth/refresh`,
          { refreshToken },
          { headers: { 'Content-Type': 'application/json' }, timeout: 10000 }
        );

        const authData = refreshResponse.data?.data;
        if (!authData?.accessToken) {
          throw new Error('Refresh response missing access token');
        }

        setAuthSession(authData);
        processQueue(null, authData.accessToken);
        originalRequest.headers.Authorization = `Bearer ${authData.accessToken}`;
        return axiosClient(originalRequest);
      } catch (refreshError) {
        const normalized = normalizeError(refreshError);
        processQueue(normalized, null);
        clearAuthSession();
        return Promise.reject(normalized);
      } finally {
        isRefreshing = false;
      }
    }

    return Promise.reject(normalizeError(error));
  }
);

export { API_BASE_URL };
export default axiosClient;
