import React, { createContext, useContext, useState, useEffect } from 'react';
import { api } from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('ahaan_user');
    return saved ? JSON.parse(saved) : null;
  });

  useEffect(() => {
    const token = localStorage.getItem('ahaan_access_token');
    if (token && !user) {
      api.get('/user/profile')
        .then((u) => {
          setUser(u);
          localStorage.setItem('ahaan_user', JSON.stringify(u));
        })
        .catch(() => logout());
    }
  }, []);

  function saveAuth(authRes) {
    localStorage.setItem('ahaan_access_token', authRes.accessToken);
    localStorage.setItem('ahaan_refresh_token', authRes.refreshToken);
    localStorage.setItem('ahaan_user', JSON.stringify(authRes.user));
    setUser(authRes.user);
  }

  function logout() {
    localStorage.removeItem('ahaan_access_token');
    localStorage.removeItem('ahaan_refresh_token');
    localStorage.removeItem('ahaan_user');
    setUser(null);
  }

  const isAdmin = user && ['OWNER', 'CATALOGUE_MANAGER', 'ORDER_STAFF', 'MARKETING_MANAGER'].includes(user.role);

  return (
    <AuthContext.Provider value={{ user, isAdmin, saveAuth, logout, setUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
