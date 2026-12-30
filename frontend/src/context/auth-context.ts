import { createContext } from 'react';
import type { Me } from '../types';

export type AuthContextValue = {
  user: Me | null;           // null = not logged in
  checking: boolean;         // true while we verify a saved login on page load
  login: (username: string, password: string) => Promise<Me>;
  logout: () => void;
};

export const AuthContext = createContext<AuthContextValue | null>(null);
