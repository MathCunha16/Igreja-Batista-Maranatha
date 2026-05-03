import { createLazyFileRoute } from '@tanstack/react-router';
import { AdminCreateMinistry } from '@/features/ministries/components/AdminCreateMinistry';

function AdminMinistriesNewPage() {
  return <AdminCreateMinistry />;
}

export const Route = createLazyFileRoute('/admin/ministerios/novo')({
  component: AdminMinistriesNewPage,
});
