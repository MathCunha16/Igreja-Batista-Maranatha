import { createLazyFileRoute } from '@tanstack/react-router';
import { Suspense } from 'react';
import { Loader, Center } from '@mantine/core';
import { AdminEditMinistry } from '@/features/ministries/components/AdminEditMinistry';

function AdminMinistryEditPage() {
  const { ministryId } = Route.useParams();

  return (
    <Suspense fallback={<Center h={200}><Loader /></Center>}>
      <AdminEditMinistry ministryId={ministryId} />
    </Suspense>
  );
}

export const Route = createLazyFileRoute('/admin/ministerios/$ministryId/editar')({
  component: AdminMinistryEditPage,
});
