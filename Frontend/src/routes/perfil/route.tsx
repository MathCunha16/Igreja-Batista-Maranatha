import { createFileRoute, redirect } from '@tanstack/react-router';
import { useAuthStore } from '@/store/useAuthStore';

export const Route = createFileRoute('/perfil')({
  beforeLoad: () => {
    const authStorageStr = localStorage.getItem('auth-storage');
    const authState = authStorageStr ? JSON.parse(authStorageStr) : null;
    const token = authState?.state?.accessToken;

    if (!token) {
      throw redirect({
        to: '/login',
        search: { redirect: '/perfil' },
      });
    }
  },
});
