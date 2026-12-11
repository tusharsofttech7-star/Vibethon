const ACCESS_TOKEN_KEY = 'restrodesk_access_token';
const REFRESH_TOKEN_KEY = 'restrodesk_refresh_token';
const USER_KEY = 'restrodesk_user';
const AUTH_EVENT = 'restrodesk:auth-changed';

export function getAccessToken() {
  return localStorage.getItem(ACCESS_TOKEN_KEY);
}

export function getRefreshToken() {
  return localStorage.getItem(REFRESH_TOKEN_KEY);
}

export function getStoredUser() {
  try {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function setAuthSession(authData) {
  if (!authData) return;
  if (authData.accessToken) {
    localStorage.setItem(ACCESS_TOKEN_KEY, authData.accessToken);
  }
  if (authData.refreshToken) {
    localStorage.setItem(REFRESH_TOKEN_KEY, authData.refreshToken);
  }
  if (authData.user) {
    localStorage.setItem(USER_KEY, JSON.stringify(authData.user));
  }
  window.dispatchEvent(new CustomEvent(AUTH_EVENT, { detail: authData.user || getStoredUser() }));
}

export function setStoredUser(user) {
  if (!user) return;
  localStorage.setItem(USER_KEY, JSON.stringify(user));
  window.dispatchEvent(new CustomEvent(AUTH_EVENT, { detail: user }));
}

export function clearAuthSession() {
  localStorage.removeItem(ACCESS_TOKEN_KEY);
  localStorage.removeItem(REFRESH_TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
  window.dispatchEvent(new CustomEvent(AUTH_EVENT, { detail: null }));
}

export function subscribeAuthChange(listener) {
  const handler = (event) => listener(event.detail);
  window.addEventListener(AUTH_EVENT, handler);
  return () => window.removeEventListener(AUTH_EVENT, handler);
}
