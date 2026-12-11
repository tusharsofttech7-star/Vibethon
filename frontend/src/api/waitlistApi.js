import axiosClient from './axiosClient';

export async function fetchWaitlist({ status, date, page = 0, size = 10 } = {}) {
  const params = { page, size };
  if (status) params.status = status;
  if (date) params.date = date;
  const response = await axiosClient.get('/api/staff/waitlist', { params });
  return response.data;
}

export async function addWaitlistEntry(payload) {
  const response = await axiosClient.post('/api/waitlist', payload);
  return response.data;
}

export async function assignWaitlistTable(waitlistId, { tableId = null, seatImmediately = true } = {}) {
  const response = await axiosClient.post(`/api/staff/waitlist/${waitlistId}/assign`, {
    tableId,
    seatImmediately,
  });
  return response.data;
}

export async function updateWaitlistStatus(waitlistId, status) {
  const response = await axiosClient.patch(`/api/staff/waitlist/${waitlistId}/status`, { status });
  return response.data;
}

export async function cancelWaitlistEntry(id) {
  const response = await axiosClient.post(`/api/waitlist/${id}/cancel`);
  return response.data;
}
