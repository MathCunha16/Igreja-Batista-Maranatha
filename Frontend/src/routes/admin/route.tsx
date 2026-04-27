import { createFileRoute, redirect } from '@tanstack/react-router';

export const Route = createFileRoute('/admin')({
  beforeLoad: () => {
    const authStorage = localStorage.getItem('auth-storage');
    const authState = authStorage ? JSON.parse(authStorage) : null;
    const accessToken = authState?.state?.accessToken;

    if (!accessToken) {
      throw redirect({ to: '/login' });
    }
  },
});
