import { useCallback } from 'react';
import { Paper, Text, Group, Badge, ActionIcon, Stack } from '@mantine/core';
import { IconTrash, IconCheck, IconClock, IconUser } from '@tabler/icons-react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { notifications } from '@mantine/notifications';
import { prayerRequestsApi } from '../api/prayerRequestsApi';
import type { PrayerFeedResponse } from '../types';

interface PrayerRequestCardProps {
  request: PrayerFeedResponse;
  showStatus?: boolean;
  showDelete?: boolean;
  showStatusUpdate?: boolean;
}

const statusLabel: Record<string, { label: string; color: string; icon: React.ReactNode }> = {
  RECEIVED: { label: 'Recebido', color: 'blue', icon: <IconClock size={12} /> },
  PRAYED: { label: 'Orado', color: 'green', icon: <IconCheck size={12} /> },
};

export function PrayerRequestCard({
  request,
  showStatus = false,
  showDelete = false,
  showStatusUpdate = false,
}: PrayerRequestCardProps) {
  const queryClient = useQueryClient();

  const deleteMutation = useMutation({
    mutationFn: () => prayerRequestsApi.delete(request.id),
    onSuccess: () => {
      notifications.show({ title: 'Removido', message: 'Pedido de oração removido.', color: 'green' });
      queryClient.invalidateQueries({ queryKey: ['prayer-requests'] });
    },
    onError: () => {
      notifications.show({ title: 'Erro', message: 'Não foi possível remover o pedido.', color: 'red' });
    },
  });

  const statusMutation = useMutation({
    mutationFn: (status: 'RECEIVED' | 'PRAYED') =>
      prayerRequestsApi.updateStatus(request.id, { status }),
    onSuccess: () => {
      notifications.show({ title: 'Status atualizado', message: 'Pedido marcado como orado! 🙏', color: 'green' });
      queryClient.invalidateQueries({ queryKey: ['prayer-requests'] });
    },
    onError: () => {
      notifications.show({ title: 'Erro', message: 'Não foi possível atualizar o status.', color: 'red' });
    },
  });

  const formattedDate = useCallback(() => {
    return new Date(request.createdAt).toLocaleDateString('pt-BR', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
    });
  }, [request.createdAt]);

  const statusInfo = request.status ? statusLabel[request.status] : null;
  const isPrayed = request.status === 'PRAYED';

  return (
    <Paper
      p="md"
      radius="md"
      withBorder
      style={{
        borderColor: isPrayed
          ? 'var(--mantine-color-green-9)'
          : 'var(--mantine-color-dark-6)',
        background: isPrayed
          ? 'linear-gradient(135deg, rgba(34,197,94,0.04) 0%, transparent 60%)'
          : 'transparent',
        transition: 'all 0.2s ease',
      }}
    >
      <Stack gap="xs">
        <Group justify="space-between" align="flex-start">
          <Group gap="xs">
            <IconUser size={14} color="var(--mantine-color-dimmed)" />
            <Text size="sm" fw={600} c={request.authorName === 'Anônimo' ? 'dimmed' : 'white'}>
              {request.authorName}
            </Text>
            <Text size="xs" c="dimmed">· {formattedDate()}</Text>
          </Group>

          <Group gap="xs">
            {showStatus && statusInfo && (
              <Badge
                size="sm"
                color={statusInfo.color}
                variant="light"
                leftSection={statusInfo.icon}
              >
                {statusInfo.label}
              </Badge>
            )}

            {showStatusUpdate && !isPrayed && (
              <ActionIcon
                size="sm"
                variant="light"
                color="green"
                title="Marcar como orado"
                loading={statusMutation.isPending}
                onClick={() => statusMutation.mutate('PRAYED')}
              >
                <IconCheck size={14} />
              </ActionIcon>
            )}

            {showDelete && (
              <ActionIcon
                size="sm"
                variant="subtle"
                color="red"
                title="Remover pedido"
                loading={deleteMutation.isPending}
                onClick={() => deleteMutation.mutate()}
              >
                <IconTrash size={14} />
              </ActionIcon>
            )}
          </Group>
        </Group>

        <Text
          size="sm"
          style={{
            lineHeight: 1.7,
            color: 'var(--mantine-color-gray-3)',
            fontStyle: 'italic',
          }}
        >
          "{request.text}"
        </Text>
      </Stack>
    </Paper>
  );
}
