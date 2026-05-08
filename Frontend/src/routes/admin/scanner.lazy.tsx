import { createLazyFileRoute } from '@tanstack/react-router';
import { AdminScanner } from '@/features/registrations/components/AdminScanner';

export const Route = createLazyFileRoute('/admin/scanner')({
  component: () => <AdminScanner />,
});
