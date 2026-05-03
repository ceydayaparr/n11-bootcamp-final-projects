import { create } from 'zustand';
import { persist } from 'zustand/middleware';

interface AuthState {
  username: string | null;
  token: string | null;
  isAuthenticated: boolean;
  login: (username: string, token: string) => void;
  logout: () => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      username: null,
      token: null,
      isAuthenticated: false,
      login: (username, token) => {
        localStorage.setItem('authToken', token);
        localStorage.setItem('username', username);
        set({ username, token, isAuthenticated: true });
      },
      logout: () => {
        localStorage.removeItem('authToken');
        localStorage.removeItem('username');
        set({ username: null, token: null, isAuthenticated: false });
      },
    }),
    { name: 'auth-storage' }
  )
);
