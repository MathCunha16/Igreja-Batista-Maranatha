import { createLazyFileRoute } from '@tanstack/react-router';
import { lazy, Suspense } from 'react';

const ForgotPasswordForm = lazy(() => import('@/features/auth/components/ForgotPasswordForm').then(m => ({ default: m.ForgotPasswordForm })));

export const Route = createLazyFileRoute('/recuperar-senha')({
  component: () => (
    <Suspense fallback={<div>Carregando...</div>}>
      <ForgotPasswordForm />
    </Suspense>
  ),
});
