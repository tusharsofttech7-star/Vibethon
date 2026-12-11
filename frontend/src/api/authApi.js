import axiosClient from './axiosClient';

export async function loginUser(payload) {
  const response = await axiosClient.post('/api/auth/login', payload);
  return response.data;
}

export async function logoutUser(refreshToken) {
  const response = await axiosClient.post('/api/auth/logout', { refreshToken });
  return response.data;
}

export async function fetchCurrentUser() {
  const response = await axiosClient.get('/api/auth/me');
  return response.data;
}
