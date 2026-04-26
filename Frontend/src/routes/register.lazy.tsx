import { createLazyFileRoute } from '@tanstack/react-router';
import { lazy, Suspense } from 'react';

const RegisterForm = lazy(() => import('@/features/auth/components/RegisterForm').then(m => ({ default: m.RegisterForm })));

export const Route = createLazyFileRoute('/register')({
  component: () => (
    <Suspense fallback={<div>Loading Register...</div>}>
      <RegisterForm />
    </Suspense>
  ),
});
