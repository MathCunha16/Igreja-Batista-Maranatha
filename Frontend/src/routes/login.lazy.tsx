import { createLazyFileRoute } from '@tanstack/react-router';
import { lazy, Suspense } from 'react';

const LoginForm = lazy(() => import('@/features/auth/components/LoginForm').then(m => ({ default: m.LoginForm })));

export const Route = createLazyFileRoute('/login')({
  component: () => (
    <Suspense fallback={<div>Loading Login...</div>}>
      <LoginForm />
    </Suspense>
  ),
});
