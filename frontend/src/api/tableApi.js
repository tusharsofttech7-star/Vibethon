import axiosClient from './axiosClient';

export async function fetchRestaurantSettings() {
  const response = await axiosClient.get('/api/restaurant/settings');
  return response.data;
}

export async function fetchActiveTables(params = {}) {
  const response = await axiosClient.get('/api/tables', { params });
  return response.data;
}

export async function checkAvailability({ date, time, partySize }) {
  const response = await axiosClient.get('/api/tables/availability', {
    params: { date, time, partySize },
  });
  return response.data;
}

export async function updateTableStatus(tableId, status) {
  const response = await axiosClient.patch(`/api/staff/tables/${tableId}/status`, { status });
  return response.data;
}

export async function fetchAllTablesManager() {
  const response = await axiosClient.get('/api/admin/tables');
  return response.data;
}

export async function createTable(payload) {
  const response = await axiosClient.post('/api/admin/tables', payload);
  return response.data;
}

export async function updateTable(id, payload) {
  const response = await axiosClient.put(`/api/admin/tables/${id}`, payload);
  return response.data;
}

export async function deleteOrRetireTable(id) {
  const response = await axiosClient.delete(`/api/admin/tables/${id}`);
  return response.data;
}
