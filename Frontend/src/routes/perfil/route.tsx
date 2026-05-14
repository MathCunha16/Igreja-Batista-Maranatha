import { createFileRoute, redirect, Outlet, useNavigate } from '@tanstack/react-router';
import { useAuthStore } from '@/store/useAuthStore';
import { useEffect } from 'react';

function PerfilLayout() {
  const navigate = useNavigate();
  const accessToken = useAuthStore((state) => state.accessToken);

  useEffect(() => {
    if (!accessToken) {
      navigate({ to: '/' as never });
    }
  }, [accessToken, navigate]);

  return <Outlet />;
}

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
  component: PerfilLayout,
});
