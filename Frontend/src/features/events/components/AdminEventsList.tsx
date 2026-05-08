import React, { useState, useEffect } from 'react';
import { Table, Button, Group, Title, ActionIcon, Avatar, Text, Modal, Badge, Alert } from '@mantine/core';
import { IconPlus, IconEdit, IconTrash, IconAlertTriangle } from '@tabler/icons-react';
import { Link, useNavigate } from '@tanstack/react-router';
import { useEvents, useDeleteEvent, useCancelEvent } from '../hooks/useEvents';
import { notifications } from '@mantine/notifications';
import type { EventViewResponse } from '../types';

export const AdminEventsList: React.FC = () => {
  const { data } = useEvents(0, 100);
  const navigate = useNavigate();
  const deleteMutation = useDeleteEvent();
  const cancelMutation = useCancelEvent();
  
  const [actionEvent, setActionEvent] = useState<{ id: string; title: string; hasRegistrations: boolean } | null>(null);
  const [cooldown, setCooldown] = useState(0);

  useEffect(() => {
    let timer: ReturnType<typeof setTimeout>;
    if (cooldown > 0) {
      timer = setTimeout(() => setCooldown(c => c - 1), 1000);
    }
    return () => clearTimeout(timer);
  }, [cooldown]);

  const confirmAction = () => {
    if (!actionEvent) return;
    
    if (actionEvent.hasRegistrations) {
      cancelMutation.mutate(actionEvent.id, {
        onSuccess: () => {
          notifications.show({ title: 'Cancelado', message: 'Evento cancelado e reembolsos iniciados', color: 'green' });
          setActionEvent(null);
        },
        onError: () => {
          notifications.show({ title: 'Erro', message: 'Falha ao cancelar evento', color: 'red' });
          setActionEvent(null);
        }
      });
    } else {
      deleteMutation.mutate(actionEvent.id, {
        onSuccess: () => {
          notifications.show({ title: 'Sucesso', message: 'Evento removido com sucesso', color: 'green' });
          setActionEvent(null);
        },
        onError: () => {
          notifications.show({ title: 'Erro', message: 'Falha ao remover evento', color: 'red' });
          setActionEvent(null);
        }
      });
    }
  };

  const handleDeleteClick = (event: EventViewResponse) => {
    setActionEvent({ id: event.id, title: event.title, hasRegistrations: event.hasRegistrations });
    if (event.hasRegistrations) {
      setCooldown(5);
    } else {
      setCooldown(0);
    }
  };

  return (
    <div>
      <Group justify="space-between" mb="lg">
        <Title order={2} c="white">Eventos</Title>
        <Button 
          component={Link as React.ElementType} 
          to="/admin/eventos/novo" 
          leftSection={<IconPlus size={16} />}
        >
          Novo Evento
        </Button>
      </Group>

      <Table highlightOnHover verticalSpacing="sm">
        <Table.Thead>
          <Table.Tr>
            <Table.Th>Evento</Table.Th>
            <Table.Th>Data do Evento</Table.Th>
            <Table.Th>Status</Table.Th>
            <Table.Th ta="right">Ações</Table.Th>
          </Table.Tr>
        </Table.Thead>
        <Table.Tbody>
          {data.content.map((event) => (
            <Table.Tr 
              key={event.id}
              style={{ cursor: 'pointer' }}
              onClick={() => navigate({ to: "/admin/eventos/$eventId" as string, params: { eventId: event.id } as Record<string, string> })}
            >
              <Table.Td>
                <Group gap="sm">
                  <Avatar src={event.bannerUrl} radius="md" />
                  <div>
                    <Text fw={500} c="white">{event.title}</Text>
                    <Text size="xs" c="dimmed" lineClamp={1} w={200}>{event.location}</Text>
                  </div>
                </Group>
              </Table.Td>
              <Table.Td>
                {new Date(event.startDate).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' })}
              </Table.Td>
              <Table.Td>
                <Badge color={event.active ? 'blue' : 'gray'}>
                  {event.active ? 'Ativo' : 'Encerrado'}
                </Badge>
              </Table.Td>
              <Table.Td ta="right">
                <Group gap={8} justify="flex-end">
                  <ActionIcon 
                    variant="light" 
                    color="orange"
                    onClick={(e) => {
                      e.stopPropagation();
                      navigate({ to: "/admin/eventos/$eventId/editar" as string, params: { eventId: event.id } as Record<string, string> });
                    }}
                    title="Editar"
                  >
                    <IconEdit size={18} />
                  </ActionIcon>
                  <ActionIcon 
                    variant="light" 
                    color="red"
                    onClick={(e) => {
                      e.stopPropagation();
                      handleDeleteClick(event);
                    }}
                    title={!event.active && event.hasRegistrations ? "Evento inativo/cancelado" : "Deletar"}
                    disabled={!event.active && event.hasRegistrations}
                  >
                    <IconTrash size={18} />
                  </ActionIcon>
                </Group>
              </Table.Td>
            </Table.Tr>
          ))}
          {data.content.length === 0 && (
            <Table.Tr>
              <Table.Td colSpan={4} ta="center">
                <Text c="dimmed">Nenhum evento cadastrado.</Text>
              </Table.Td>
            </Table.Tr>
          )}
        </Table.Tbody>
      </Table>

      <Modal opened={!!actionEvent} onClose={() => setActionEvent(null)} title={actionEvent?.hasRegistrations ? 'Confirmar Cancelamento' : 'Confirmar Exclusão'} centered>
        {actionEvent?.hasRegistrations ? (
          <Alert 
            icon={<IconAlertTriangle size={24} color="white" />} 
            title="AÇÃO DESTRUTIVA: CANCELAMENTO E REEMBOLSO" 
            variant="filled"
            mb="lg"
            styles={{ 
              root: { backgroundColor: '#c92a2a' },
              title: { fontWeight: 900, fontSize: '1.1rem', color: 'white' },
              message: { color: 'white' }
            }}
          >
            Este evento possui inscrições ativas! Confirmar esta ação fará com que o evento seja <b>CANCELADO IRREVERSIVELMENTE</b>. 
            <br /><br />
            O sistema irá <b>ESTORNAR AUTOMATICAMENTE</b> o pagamento de todos os ingressos já vendidos e os participantes serão notificados. 
            <br /><br />
            <b>Esta ação não tem volta.</b> Você tem certeza absoluta de que deseja causar este impacto financeiro e logístico?
          </Alert>
        ) : (
          <Text size="sm" mb="lg">
            Tem certeza que deseja remover este evento? Esta ação não pode ser desfeita.
          </Text>
        )}
        <Group justify="flex-end">
          <Button variant="default" onClick={() => setActionEvent(null)}>Voltar</Button>
          <Button 
            onClick={confirmAction} 
            loading={deleteMutation.isPending || cancelMutation.isPending}
            disabled={cooldown > 0}
            style={actionEvent?.hasRegistrations ? { backgroundColor: '#c92a2a' } : {}}
            color={!actionEvent?.hasRegistrations ? 'red' : undefined}
          >
            {actionEvent?.hasRegistrations 
              ? (cooldown > 0 ? `Aguarde ${cooldown}s` : 'Confirmar Cancelamento e Reembolsos') 
              : 'Remover Evento'}
          </Button>
        </Group>
      </Modal>
    </div>
  );
};
