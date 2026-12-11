export function isManagerRole(role) {
  return role === 'MANAGER' || role === 'ADMIN';
}

export function isWaiterRole(role) {
  return role === 'WAITER' || role === 'STAFF';
}

export function isEmployeeRole(role) {
  return isManagerRole(role) || isWaiterRole(role);
}

export function formatRoleLabel(role) {
  if (isManagerRole(role)) return 'Manager';
  if (isWaiterRole(role)) return 'Waiter';
  return role || 'Employee';
}

export function getTableStatusBadge(status) {
  switch (status) {
    case 'AVAILABLE':
      return { variant: 'success', label: 'Available' };
    case 'RESERVED':
      return { variant: 'warning', label: 'Reserved' };
    case 'OCCUPIED':
      return { variant: 'info', label: 'Occupied' };
    case 'CLEANING':
      return { variant: 'purple', label: 'Cleaning' };
    default:
      return { variant: 'neutral', label: status || 'Unknown' };
  }
}

export function getReservationStatusBadge(status) {
  switch (status) {
    case 'CONFIRMED':
      return { variant: 'info', label: 'Confirmed' };
    case 'CHECKED_IN':
      return { variant: 'warning', label: 'Checked In' };
    case 'SEATED':
      return { variant: 'purple', label: 'Seated' };
    case 'COMPLETED':
      return { variant: 'success', label: 'Completed' };
    case 'CANCELLED':
      return { variant: 'error', label: 'Cancelled' };
    case 'NO_SHOW':
      return { variant: 'neutral', label: 'No Show' };
    default:
      return { variant: 'neutral', label: status || 'Unknown' };
  }
}

export function getWaitlistStatusBadge(status) {
  switch (status) {
    case 'WAITING':
      return { variant: 'warning', label: 'Waiting' };
    case 'NOTIFIED':
      return { variant: 'info', label: 'Table Ready' };
    case 'SEATED':
      return { variant: 'success', label: 'Seated' };
    case 'CANCELLED':
      return { variant: 'error', label: 'Cancelled' };
    case 'EXPIRED':
      return { variant: 'neutral', label: 'Expired' };
    default:
      return { variant: 'neutral', label: status || 'Unknown' };
  }
}

export function formatLocalDate(dateObj = new Date()) {
  const y = dateObj.getFullYear();
  const m = String(dateObj.getMonth() + 1).padStart(2, '0');
  const d = String(dateObj.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

export function getSuggestedBookingSlot(openTime = '10:00', closeTime = '23:00', durationMin = 90) {
  const now = new Date();
  const [closeH, closeM] = closeTime.split(':').map(Number);
  const closeMinutes = closeH * 60 + closeM;
  const [openH, openM] = openTime.split(':').map(Number);
  const openMinutes = openH * 60 + openM;

  const latestStartMinutes = closeMinutes - durationMin;
  const nowMinutes = now.getHours() * 60 + now.getMinutes();
  const nextSlot = Math.ceil((nowMinutes + 30) / 30) * 30;
  const todayStr = formatLocalDate(now);

  if (nextSlot <= latestStartMinutes) {
    const preferredToday = Math.max(openMinutes, Math.min(19 * 60, latestStartMinutes));
    const chosenMinutes = nowMinutes < 18 * 60 ? preferredToday : nextSlot;
    return { date: todayStr, time: formatMinutesToTime(chosenMinutes) };
  }

  const tomorrow = new Date(now);
  tomorrow.setDate(tomorrow.getDate() + 1);
  const fallback = Math.max(openMinutes, Math.min(19 * 60, latestStartMinutes));
  return { date: formatLocalDate(tomorrow), time: formatMinutesToTime(fallback) };
}

export function formatMinutesToTime(totalMinutes) {
  const h = String(Math.floor(totalMinutes / 60)).padStart(2, '0');
  const m = String(totalMinutes % 60).padStart(2, '0');
  return `${h}:${m}`;
}

export function formatTimeDisplay(timeStr) {
  if (!timeStr) return '—';
  return timeStr.slice(0, 5);
}
