import { createLazyFileRoute } from '@tanstack/react-router';
import { Suspense } from 'react';
import { Loader, Center } from '@mantine/core';
import { AdminMinistryMembersList } from '@/features/ministries/components/AdminMinistryMembersList';

function AdminMinistryMembersPage() {
  const { ministryId } = Route.useParams();

  return (
    <Suspense fallback={<Center h={200}><Loader /></Center>}>
      <AdminMinistryMembersList ministryId={ministryId} />
    </Suspense>
  );
}

export const Route = createLazyFileRoute('/admin/ministerios/$ministryId/membros')({
  component: AdminMinistryMembersPage,
});
