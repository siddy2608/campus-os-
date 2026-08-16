import { createContext, useContext, useMemo, useState } from 'react';
import axiosInstance from '../api/axiosInstance.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => sessionStorage.getItem('campusos.token'));
  const [user, setUser] = useState(() => {
    const stored = sessionStorage.getItem('campusos.user');
    return stored ? JSON.parse(stored) : null;
  });

  async function login(email, password) {
    const response = await axiosInstance.post('/api/auth/login', { email, password });
    const auth = response.data.data;
    if (auth.twoFactorRequired) {
      return auth;
    }
    sessionStorage.setItem('campusos.token', auth.token);
    sessionStorage.setItem('campusos.user', JSON.stringify(auth.user));
    setToken(auth.token);
    setUser(auth.user);
    return auth;
  }

  async function verifyTwoFactor(challengeId, code) {
    const response = await axiosInstance.post('/api/auth/2fa/verify', { challengeId, code });
    const auth = response.data.data;
    sessionStorage.setItem('campusos.token', auth.token);
    sessionStorage.setItem('campusos.user', JSON.stringify(auth.user));
    setToken(auth.token);
    setUser(auth.user);
    return auth;
  }

  async function register(payload) {
    const response = await axiosInstance.post('/api/auth/register', payload);
    const auth = response.data.data;
    sessionStorage.setItem('campusos.token', auth.token);
    sessionStorage.setItem('campusos.user', JSON.stringify(auth.user));
    setToken(auth.token);
    setUser(auth.user);
    return auth.user;
  }

  function logout() {
    axiosInstance.post('/api/auth/logout').catch(() => {});
    sessionStorage.removeItem('campusos.token');
    sessionStorage.removeItem('campusos.user');
    setToken(null);
    setUser(null);
  }

  const value = useMemo(() => ({ token, user, isAuthenticated: Boolean(token), login, verifyTwoFactor, register, logout }), [token, user]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return context;
}
