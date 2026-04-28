import { createLazyFileRoute } from '@tanstack/react-router';
import { lazy, Suspense, useState } from 'react';
import { Title, Group, Center, Loader, Stack, Text, Pagination, Badge } from '@mantine/core';
import { IconHeartHandshake } from '@tabler/icons-react';
import { useAdminPrayerRequests } from '@/features/prayer-requests/hooks/usePrayerRequests';
import { PrayerRequestCard } from '@/features/prayer-requests/components/PrayerRequestCard';

export const Route = createLazyFileRoute('/admin/oracao/')({
  component: AdminOracaoPage,
});

function AdminOracaoPage() {
  return (
    <>
      <Group justify="space-between" mb="xl">
        <Group gap="sm">
          <IconHeartHandshake size={28} color="var(--mantine-color-vibe-purple-4)" />
          <Title order={2} c="white">Pedidos de Oração</Title>
        </Group>
      </Group>

      <Suspense fallback={<Center py="xl"><Loader color="vibe-purple" /></Center>}>
        <AdminPrayerFeed />
      </Suspense>
    </>
  );
}

function AdminPrayerFeed() {
  const [page, setPage] = useState(1);
  const { data } = useAdminPrayerRequests(page - 1, 15);

  if (data.content.length === 0) {
    return (
      <Center py="xl">
        <Text c="dimmed">Nenhum pedido de oração encontrado.</Text>
      </Center>
    );
  }

  return (
    <Stack gap="md">
      <Group gap="xs" mb="sm">
        <Text fw={600} size="lg">Todos os pedidos</Text>
        <Badge variant="light" color="vibe-purple">{data.page.totalElements ?? data.content.length} total</Badge>
      </Group>

      {data.content.map((request) => (
        <PrayerRequestCard
          key={request.id}
          request={request}
          showStatus={true}
          showDelete={true}
          showStatusUpdate={true}
        />
      ))}

      {data.page.totalPages > 1 && (
        <Group justify="center" mt="lg">
          <Pagination
            total={data.page.totalPages}
            value={page}
            onChange={setPage}
            color="vibe-purple"
            radius="md"
          />
        </Group>
      )}
    </Stack>
  );
}
