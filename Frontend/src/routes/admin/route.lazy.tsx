import { createLazyFileRoute } from '@tanstack/react-router';
import { AdminLayout } from '@/components/AdminLayout';

export const Route = createLazyFileRoute('/admin')({
  component: AdminLayout,
});
