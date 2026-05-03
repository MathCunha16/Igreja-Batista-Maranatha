import { createLazyFileRoute } from '@tanstack/react-router';
import { Suspense } from 'react';
import { Loader, Center } from '@mantine/core';
import { AdminMinistriesList } from '@/features/ministries/components/AdminMinistriesList';

function AdminMinistriesPage() {
  return (
    <Suspense fallback={<Center h={200}><Loader /></Center>}>
      <AdminMinistriesList />
    </Suspense>
  );
}

export const Route = createLazyFileRoute('/admin/ministerios/')({
  component: AdminMinistriesPage,
});
