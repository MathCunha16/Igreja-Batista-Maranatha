import { useState, useCallback, useMemo } from 'react';
import { Stack, Text, Center, Pagination, Group, Divider } from '@mantine/core';
import { IconBell } from '@tabler/icons-react';
import { useNotices } from '../hooks/useNotices';
import { NoticeCard } from './NoticeCard';
import type { NoticeViewResponse } from '../types';

const PAGE_SIZE = 5;

interface NoticesFeedProps {
  isAdmin?: boolean;
  onEdit?: (notice: NoticeViewResponse) => void;
  onDelete?: (notice: NoticeViewResponse) => void;
}

export function NoticesFeed({ isAdmin = false, onEdit, onDelete }: NoticesFeedProps) {
  const [page, setPage] = useState(1);
  const { data } = useNotices(page - 1, PAGE_SIZE);

  const { highlighted, regular } = useMemo(() => ({
    highlighted: data.content.filter((n) => n.highlighted),
    regular: data.content.filter((n) => !n.highlighted),
  }), [data.content]);

  const handleEdit = useCallback((notice: NoticeViewResponse) => onEdit?.(notice), [onEdit]);
  const handleDelete = useCallback((notice: NoticeViewResponse) => onDelete?.(notice), [onDelete]);

  const handlePageChange = useCallback((p: number) => {
    setPage(p);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, []);

  if (data.content.length === 0) {
    return (
      <Center py={100}>
        <Stack align="center" gap="md">
          <div style={{
            width: 80,
            height: 80,
            borderRadius: '50%',
            background: 'rgba(172,88,233,0.08)',
            border: '1px solid rgba(172,88,233,0.2)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
          }}>
            <IconBell size={32} color="var(--mantine-color-dimmed)" />
          </div>
          <Text c="dimmed" size="md">Nenhum aviso publicado ainda.</Text>
        </Stack>
      </Center>
    );
  }

  return (
    <Stack gap={0}>
      {/* Hero highlights — one per row, full-width cinematic */}
      {highlighted.map((notice) => (
        <div key={notice.id} style={{ marginBottom: 24 }}>
          <NoticeCard notice={notice} isAdmin={isAdmin} onEdit={handleEdit} onDelete={handleDelete} />
        </div>
      ))}

      {/* Divider between sections */}
      {highlighted.length > 0 && regular.length > 0 && (
        <Divider
          label={
            <Text size="xs" c="dimmed" tt="uppercase" fw={600} style={{ letterSpacing: '0.1em' }}>
              Outros avisos
            </Text>
          }
          labelPosition="left"
          color="dark.5"
          mb="md"
          mt="xs"
        />
      )}

      {/* Timeline feed for regular notices */}
      <Stack gap={0}>
        {regular.map((notice) => (
          <NoticeCard key={notice.id} notice={notice} isAdmin={isAdmin} onEdit={handleEdit} onDelete={handleDelete} />
        ))}
      </Stack>

      {/* Proper pagination with prev/next */}
      {data.page.totalPages > 1 && (
        <Group justify="center" mt="xl" pb="md">
          <Pagination
            total={data.page.totalPages}
            value={page}
            onChange={handlePageChange}
            color="vibe-purple"
            radius="md"
            withEdges
          />
        </Group>
      )}
    </Stack>
  );
}
