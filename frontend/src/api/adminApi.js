import axiosClient from './axiosClient';

export async function fetchStaffAccounts({ search, role, page = 0, size = 10 } = {}) {
  const params = { page, size };
  if (search) params.search = search;
  if (role) params.role = role;
  const response = await axiosClient.get('/api/admin/staff', { params });
  return response.data;
}

export async function createStaffAccount(payload) {
  const response = await axiosClient.post('/api/admin/staff', payload);
  return response.data;
}

export async function updateStaffAccountStatus(id, active) {
  const response = await axiosClient.patch(`/api/admin/staff/${id}/status`, { active });
  return response.data;
}

export async function updateStaffAccountRole(id, role) {
  const response = await axiosClient.patch(`/api/admin/staff/${id}/role`, { role });
  return response.data;
}
