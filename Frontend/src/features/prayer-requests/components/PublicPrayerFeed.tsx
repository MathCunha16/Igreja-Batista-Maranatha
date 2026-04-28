import { useState } from 'react';
import {
  Stack, Text, Center, Pagination, Group,
} from '@mantine/core';
import { usePublicPrayerFeed } from '../hooks/usePrayerRequests';
import { PrayerRequestCard } from './PrayerRequestCard';
import { IconHeartHandshake } from '@tabler/icons-react';

export function PublicPrayerFeed() {
  const [page, setPage] = useState(1);
  const { data } = usePublicPrayerFeed(page - 1, 10);

  if (data.content.length === 0) {
    return (
      <Center py="xl">
        <Stack align="center" gap="xs">
          <IconHeartHandshake size={40} color="var(--mantine-color-dimmed)" />
          <Text c="dimmed">Nenhum pedido de oração público ainda. Seja o primeiro!</Text>
        </Stack>
      </Center>
    );
  }

  return (
    <Stack gap="md">
      {data.content.map((request) => (
        <PrayerRequestCard
          key={request.id}
          request={request}
          showStatus={false}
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
