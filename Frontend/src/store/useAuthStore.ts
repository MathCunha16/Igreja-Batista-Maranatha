import { create } from "zustand";
import { persist } from "zustand/middleware";

interface AuthState {
  accessToken: string | null;
  refreshToken: string | null;
  expiresIn: number | null;

  setAuthData: (access: string, refresh: string, expires: number) => void;

  logout: () => void;
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      accessToken: null,
      refreshToken: null,
      expiresIn: null,

      setAuthData: (access, refresh, expires) =>
        set({
          accessToken: access,
          refreshToken: refresh,
          expiresIn: expires,
        }),

      logout: () =>
        set({
          accessToken: null,
          refreshToken: null,
          expiresIn: null,
        }),
    }),
    {
      name: "auth-storage",
    },
  ),
);
