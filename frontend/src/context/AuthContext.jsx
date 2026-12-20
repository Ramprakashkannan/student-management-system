import { createContext, useCallback, useEffect, useMemo, useState } from 'react';
import { authApi } from '../api/authApi';
import { UNAUTHORIZED_EVENT } from '../utils/constants';
import {
  clearSession,
  getStoredToken,
  getStoredUser,
  saveSession
} from '../utils/authStorage';
import { getApiErrorMessage } from '../utils/api';

export const AuthContext = createContext(null);

const UNAUTHENTICATED = {
  token: null,
  user: null,
  status: 'unauthenticated',
  error: null,
  notice: null
};

function initialState() {
  const token = getStoredToken();
  const user = getStoredUser();

  if (!token || !user) {
    if (token || user) {
      clearSession();
    }
    return UNAUTHENTICATED;
  }

  return {
    token,
    user,
    status: 'authenticated',
    error: null,
    notice: null
  };
}

function safeUser(payload, fallback = {}) {
  return {
    id: payload?.userId ?? payload?.id ?? fallback.id,
    email: payload?.email ?? fallback.email,
    role: payload?.role ?? fallback.role,
    studentId: payload?.studentId ?? fallback.studentId,
    teacherId: payload?.teacherId ?? fallback.teacherId
  };
}

export function AuthProvider({ children }) {
  const [state, setState] = useState(initialState);

  useEffect(() => {
    const handleUnauthorized = (event) => {
      clearSession();
      setState({
        ...UNAUTHENTICATED,
        notice: event?.detail?.message || 'Your session expired. Please log in again.'
      });
    };

    window.addEventListener(UNAUTHORIZED_EVENT, handleUnauthorized);
    return () => window.removeEventListener(UNAUTHORIZED_EVENT, handleUnauthorized);
  }, []);

  const clearNotice = useCallback(() => {
    setState((current) => ({ ...current, notice: null }));
  }, []);

  const login = useCallback(async (email, password) => {
    setState((current) => ({ ...current, error: null, notice: null }));

    try {
      const response = await authApi.login({ email, password });
      const data = response?.data;

      if (!data?.accessToken) {
        throw new Error('The server did not return an access token.');
      }

      const user = safeUser(data);
      saveSession(data.accessToken, user);
      setState({
        token: data.accessToken,
        user,
        status: 'authenticated',
        error: null,
        notice: null
      });
      return user;
    } catch (error) {
      const message = getApiErrorMessage(error, 'Login failed. Please try again.');
      setState((current) => ({
        ...current,
        status: 'unauthenticated',
        error: message
      }));
      throw error;
    }
  }, []);

  const logout = useCallback(async () => {
    try {
      await authApi.logout();
    } catch {
      // The JWT is stateless, so local logout must work even if the server is offline.
    }

    clearSession();
    setState({
      ...UNAUTHENTICATED,
      notice: 'You have been logged out.'
    });
  }, []);

  const refresh = useCallback(async () => {
    const token = getStoredToken();
    if (!token) {
      throw new Error('No saved session to refresh.');
    }

    const response = await authApi.me();
    const user = safeUser(response?.data, getStoredUser() || {});
    saveSession(token, user);
    setState((current) => ({
      ...current,
      user,
      status: 'authenticated',
      error: null
    }));
    return user;
  }, []);

  const isAuthenticated = state.status === 'authenticated';

  const hasRole = useCallback(
    (...roles) => {
      if (!isAuthenticated) {
        return false;
      }
      if (roles.length === 0) {
        return true;
      }
      return roles.includes(state.user?.role);
    },
    [isAuthenticated, state.user]
  );

  const value = useMemo(
    () => ({
      ...state,
      isAuthenticated,
      hasRole,
      login,
      logout,
      refresh,
      clearNotice
    }),
    [state, isAuthenticated, hasRole, login, logout, refresh, clearNotice]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
