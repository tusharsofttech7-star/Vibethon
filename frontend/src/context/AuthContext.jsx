import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { fetchCurrentUser, loginUser, logoutUser } from '../api/authApi';
import {
  clearAuthSession,
  getAccessToken,
  getRefreshToken,
  getStoredUser,
  setAuthSession,
  setStoredUser,
  subscribeAuthChange,
} from '../utils/authStorage';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => getStoredUser());
  const [initializing, setInitializing] = useState(Boolean(getAccessToken()));

  useEffect(() => {
    const unsubscribe = subscribeAuthChange((nextUser) => {
      setUser(nextUser);
    });

    if (getAccessToken()) {
      fetchCurrentUser()
        .then((res) => {
          if (res?.data) {
            setStoredUser(res.data);
          }
        })
        .catch(() => {
          if (!getAccessToken()) {
            setUser(null);
          }
        })
        .finally(() => setInitializing(false));
    } else {
      setInitializing(false);
    }

    return unsubscribe;
  }, []);

  const login = useCallback(async (credentials) => {
    const response = await loginUser(credentials);
    setAuthSession(response.data);
    return response.data;
  }, []);

  const logout = useCallback(async () => {
    const refreshToken = getRefreshToken();
    try {
      if (refreshToken) {
        await logoutUser(refreshToken);
      }
    } catch {
      // Clear local session regardless of server logout response
    } finally {
      clearAuthSession();
    }
  }, []);

  const value = useMemo(
    () => ({
      user,
      isAuthenticated: Boolean(user && getAccessToken()),
      initializing,
      login,
      logout,
    }),
    [user, initializing, login, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return ctx;
}
