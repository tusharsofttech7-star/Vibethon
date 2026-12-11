import axiosClient from './axiosClient';

export async function fetchDashboardSummary() {
  const response = await axiosClient.get('/api/staff/dashboard');
  return response.data;
}

export async function fetchReservations({ date, status, search, page = 0, size = 10 } = {}) {
  const params = { page, size };
  if (date) params.date = date;
  if (status) params.status = status;
  if (search) params.search = search;
  const response = await axiosClient.get('/api/staff/reservations', { params });
  return response.data;
}

export async function createReservation(payload) {
  const response = await axiosClient.post('/api/reservations', payload);
  return response.data;
}

export async function updateReservation(id, payload) {
  const response = await axiosClient.put(`/api/reservations/${id}`, payload);
  return response.data;
}

export async function cancelReservation(id) {
  const response = await axiosClient.post(`/api/reservations/${id}/cancel`);
  return response.data;
}

export async function checkInReservation(id) {
  const response = await axiosClient.post(`/api/staff/reservations/${id}/check-in`);
  return response.data;
}

export async function seatReservation(id) {
  const response = await axiosClient.post(`/api/staff/reservations/${id}/seat`);
  return response.data;
}

export async function completeReservation(id) {
  const response = await axiosClient.post(`/api/staff/reservations/${id}/complete`);
  return response.data;
}

export async function markNoShow(id) {
  const response = await axiosClient.post(`/api/staff/reservations/${id}/no-show`);
  return response.data;
}

export async function suggestWalkInTable(partySize) {
  const response = await axiosClient.get('/api/staff/walk-in/suggest', {
    params: { partySize },
  });
  return response.data;
}

export async function createWalkIn(payload) {
  const response = await axiosClient.post('/api/staff/walk-in', payload);
  return response.data;
}
