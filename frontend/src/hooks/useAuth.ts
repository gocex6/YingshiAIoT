import { useEffect, useState } from 'react';
import type { AuthUser } from '../types';
import { TOKEN_KEY, USER_KEY, clearAuthStorage, fetchCurrentUser } from '../lib/runtime';

function readStoredUser(): AuthUser | null {
  const raw = localStorage.getItem(USER_KEY);
  if (!raw) {
    return null;
  }

  try {
    return JSON.parse(raw) as AuthUser;
  } catch {
    clearAuthStorage();
    return null;
  }
}

const MOCK_AUTH: AuthUser = {
  id: 1,
  name: '管理员',
  role: 'ADMIN',
  roleCode: 'ADMIN',
  projectId: 1,
  permissions: ['*'],
};

export function useAuth() {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [authReady, setAuthReady] = useState(false);
  const skipAuth = false; // TODO: remove after dev

  useEffect(() => {
    if (skipAuth) {
      setUser(MOCK_AUTH);
      setAuthReady(true);
      return;
    }

    const onAuthExpired = () => setUser(null);
    window.addEventListener('ezviz-auth-expired', onAuthExpired);

    const token = localStorage.getItem(TOKEN_KEY);
    if (!token) {
      clearAuthStorage();
      setAuthReady(true);
      return () => window.removeEventListener('ezviz-auth-expired', onAuthExpired);
    }

    const cachedUser = readStoredUser();
    if (cachedUser) {
      setUser(cachedUser);
    }

    void fetchCurrentUser()
      .then((currentUser) => {
        localStorage.setItem(USER_KEY, JSON.stringify(currentUser));
        setUser(currentUser);
      })
      .catch(() => {
        clearAuthStorage();
        setUser(null);
      })
      .finally(() => setAuthReady(true));

    return () => window.removeEventListener('ezviz-auth-expired', onAuthExpired);
  }, []);

  const login = (token: string, authUser: AuthUser) => {
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem(USER_KEY, JSON.stringify(authUser));
    setUser(authUser);
    setAuthReady(true);
  };

  const logout = () => {
    clearAuthStorage();
    setUser(null);
  };

  return { user, authReady, login, logout };
}
