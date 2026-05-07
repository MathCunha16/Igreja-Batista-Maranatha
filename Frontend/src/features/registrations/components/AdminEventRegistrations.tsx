import React, { Suspense, useState } from 'react';
import {
  Title, Text, Badge, Group, Table, Avatar, Skeleton, Stack, Button, Modal, Alert
} from '@mantine/core';
import { IconAlertCircle } from '@tabler/icons-react';
import { useEventRegistrations, useCancelRegistration } from '../hooks/useRegistrations';
import { registrationStatusLabel, registrationStatusColor } from '../types';
import { notifications } from '@mantine/notifications';

const formatDate = (iso: string) =>
  new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });

const AdminRegistrationList: React.FC<{ eventId: string }> = ({ eventId }) => {
  const { data } = useEventRegistrations(eventId);
  const cancelMutation = useCancelRegistration();
  const [cancelId, setCancelId] = useState<string | null>(null);

  const handleCancelConfirm = () => {
    if (!cancelId) return;
    cancelMutation.mutate(cancelId, {
      onSuccess: () => {
        notifications.show({ title: 'Inscrição cancelada', message: 'A inscrição foi cancelada com sucesso.', color: 'orange' });
        setCancelId(null);
      },
      onError: (err: unknown) => {
        const e = err as { payload?: { message?: string } };
        notifications.show({ title: 'Erro', message: e.payload?.message || 'Não foi possível cancelar.', color: 'red' });
        setCancelId(null);
      },
    });
  };

  if (data.content.length === 0) {
    return <Text c="dimmed" ta="center" py="xl">Nenhuma inscrição registrada para este evento.</Text>;
  }

  return (
    <>
      <Table highlightOnHover verticalSpacing="sm" striped>
        <Table.Thead>
          <Table.Tr>
            <Table.Th>Usuário</Table.Th>
            <Table.Th>Ingresso</Table.Th>
            <Table.Th>Valor Pago</Table.Th>
            <Table.Th>Status</Table.Th>
            <Table.Th>Data</Table.Th>
            <Table.Th ta="right">Ações</Table.Th>
          </Table.Tr>
        </Table.Thead>
        <Table.Tbody>
          {data.content.map(reg => (
            <Table.Tr key={reg.id}>
              <Table.Td>
                <Group gap="xs">
                  <Avatar src={reg.profileImageUrl} size={28} radius="xl" alt={reg.fullName || 'Usuário'} />
                  <Text size="sm" c="white" fw={500}>{reg.fullName || 'Usuário Desconhecido'}</Text>
                  <Text size="xs" c="dimmed">({reg.userId.slice(0, 8)})</Text>
                </Group>
              </Table.Td>
              <Table.Td>
                <Text size="sm" c="dimmed">{reg.ticketId.slice(0, 8)}…</Text>
              </Table.Td>
              <Table.Td>
                <Text size="sm" fw={500} c="white">
                  {reg.pricePaid === 0
                    ? 'Gratuito'
                    : new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(reg.pricePaid)}
                </Text>
              </Table.Td>
              <Table.Td>
                <Group gap="xs">
                  <Badge color={registrationStatusColor[reg.status]} variant="light" size="sm">
                    {registrationStatusLabel[reg.status]}
                  </Badge>
                  {reg.checkInTime && (
                    <Badge color="green" variant="filled" size="sm">
                      Check-in
                    </Badge>
                  )}
                </Group>
              </Table.Td>
              <Table.Td>
                <Text size="xs" c="dimmed">{formatDate(reg.createdAt)}</Text>
              </Table.Td>
              <Table.Td ta="right">
                {(reg.status === 'PENDING' || reg.status === 'PAID') && !reg.checkInTime && (
                  <Button
                    size="xs"
                    variant="light"
                    color="red"
                    onClick={() => setCancelId(reg.id)}
                  >
                    Cancelar
                  </Button>
                )}
              </Table.Td>
            </Table.Tr>
          ))}
        </Table.Tbody>
      </Table>

      <Modal opened={!!cancelId} onClose={() => setCancelId(null)} title="Cancelar Inscrição" centered>
        <Alert icon={<IconAlertCircle size={18} />} color="orange" variant="light" mb="lg">
          Você está cancelando esta inscrição como administrador. Se paga, o reembolso será
          solicitado automaticamente conforme as políticas do sistema.
        </Alert>
        <Group justify="flex-end">
          <Button variant="default" onClick={() => setCancelId(null)}>Voltar</Button>
          <Button color="red" onClick={handleCancelConfirm} loading={cancelMutation.isPending}>
            Confirmar Cancelamento
          </Button>
        </Group>
      </Modal>
    </>
  );
};

export const AdminEventRegistrations: React.FC<{ eventId: string }> = ({ eventId }) => (
  <div>
    <Group justify="space-between" mb="lg">
      <Title order={4} c="white">Inscrições</Title>
    </Group>
    <Suspense fallback={
      <Stack gap="sm">
        {[1,2,3].map(i => <Skeleton key={i} height={40} radius="md" />)}
      </Stack>
    }>
      <AdminRegistrationList eventId={eventId} />
    </Suspense>
  </div>
);
