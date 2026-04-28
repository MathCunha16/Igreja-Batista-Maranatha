import { useState } from 'react';
import {
  Stack, Text, Center, Pagination, Group, Badge,
} from '@mantine/core';
import { useMyPrayerRequests } from '../hooks/usePrayerRequests';
import { PrayerRequestCard } from './PrayerRequestCard';
import { IconHeartHandshake } from '@tabler/icons-react';

export function MyPrayerFeed() {
  const [page, setPage] = useState(1);
  const { data } = useMyPrayerRequests(page - 1, 10);

  if (data.content.length === 0) {
    return (
      <Center py="xl">
        <Stack align="center" gap="xs">
          <IconHeartHandshake size={40} color="var(--mantine-color-dimmed)" />
          <Text c="dimmed">Você ainda não fez nenhum pedido de oração.</Text>
        </Stack>
      </Center>
    );
  }

  return (
    <Stack gap="md">
      <Group gap="xs">
        <Text fw={600} size="lg">Meus Pedidos</Text>
        <Badge variant="light" color="vibe-purple">{data.page.totalElements ?? data.content.length}</Badge>
      </Group>

      {data.content.map((request) => (
        <PrayerRequestCard
          key={request.id}
          request={request}
          showStatus={true}
          showDelete={true}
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
