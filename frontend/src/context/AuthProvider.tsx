import { useEffect, useState } from 'react';
import type { ReactNode } from 'react';
import { apiFetch, getAuthToken, makeBasicToken, setAuthToken } from '../services/api';
import type { Me } from '../types';
import { AuthContext } from './auth-context';

// Holds "who is logged in" for the whole app (like the master control room's status board)
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<Me | null>(null);
  const [checking, setChecking] = useState<boolean>(() => getAuthToken() !== null);

  // On page load: if a login was saved in this tab, ask the backend who it belongs to
  useEffect(() => {
    if (!getAuthToken()) return;
    apiFetch<Me>('/api/auth/me')
      .then(setUser)
      .catch(() => setAuthToken(null))
      .finally(() => setChecking(false));
  }, []);

  async function login(username: string, password: string): Promise<Me> {
    setAuthToken(makeBasicToken(username, password));
    try {
      const me = await apiFetch<Me>('/api/auth/me'); // the backend checks the password
      setUser(me);
      return me;
    } catch (error) {
      setAuthToken(null);
      throw error;
    }
  }

  function logout(): void {
    setAuthToken(null);
    setUser(null);
  }

  return (
    <AuthContext.Provider value={{ user, checking, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}
