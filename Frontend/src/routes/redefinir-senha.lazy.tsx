import { createLazyFileRoute } from '@tanstack/react-router';
import { lazy, Suspense } from 'react';
import { Route as RedefinirSenhaRoute } from './redefinir-senha';

const ResetPasswordForm = lazy(() => import('@/features/auth/components/ResetPasswordForm').then(m => ({ default: m.ResetPasswordForm })));

function RedefinirSenhaComponent() {
  const { token } = RedefinirSenhaRoute.useSearch();

  if (!token) {
    return (
      <div style={{ padding: '2rem', textAlign: 'center' }}>
        <h2>Link Inválido</h2>
        <p>O token de redefinição de senha está ausente ou é inválido.</p>
      </div>
    );
  }

  return (
    <Suspense fallback={<div>Carregando...</div>}>
      <ResetPasswordForm token={token} />
    </Suspense>
  );
}

export const Route = createLazyFileRoute('/redefinir-senha')({
  component: RedefinirSenhaComponent,
});
