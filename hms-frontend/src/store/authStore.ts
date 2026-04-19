import { create } from 'zustand';

interface User {
  id: number;
  username: string;
  email: string;
  role: string;
  fullName?: string;
}

interface AuthStore {
  user: User | null;
  token: string | null;
  isLoggedIn: boolean;
  setUser: (user: User) => void;
  setToken: (token: string) => void;
  login: (user: User, token: string) => void;
  logout: () => void;
  loadFromStorage: () => void;
}

export const useAuthStore = create<AuthStore>((set) => ({
  user: null,
  token: null,
  isLoggedIn: false,

  setUser: (user) => set({ user }),

  setToken: (token) => set({ token }),

  login: (user, token) => {
    if (!token || token.length === 0) {
      console.error('[AuthStore] Attempted to login with empty token');
      return;
    }
    console.log('[AuthStore] Storing token of length:', token.length);
    console.log('[AuthStore] Storing user:', user.username, user.role);
    localStorage.setItem('token', token);
    localStorage.setItem('user', JSON.stringify(user));
    set({ user, token, isLoggedIn: true });
  },

  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    set({ user: null, token: null, isLoggedIn: false });
  },

  loadFromStorage: () => {
    const token = localStorage.getItem('token');
    const userStr = localStorage.getItem('user');
    if (token && userStr) {
      try {
        const user = JSON.parse(userStr);
        set({ token, user, isLoggedIn: true });
      } catch {
        set({ isLoggedIn: false });
      }
    }
  },
}));
