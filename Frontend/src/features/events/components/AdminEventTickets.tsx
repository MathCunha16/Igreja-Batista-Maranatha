import React, { useState } from 'react';
import { Table, Button, Group, Title, ActionIcon, Text, Modal, Badge, Switch, TextInput, NumberInput } from '@mantine/core';
import { IconPlus, IconEdit, IconTrash } from '@tabler/icons-react';
import { useForm } from '@mantine/form';
import { notifications } from '@mantine/notifications';
import { useTickets, useCreateTicket, useUpdateTicket, useDeactivateTicket } from '../hooks/useTickets';
import type { EventTicketViewResponse } from '../types';

export const AdminEventTickets: React.FC<{ eventId: string }> = ({ eventId }) => {
  const { data } = useTickets(eventId);
  const createMutation = useCreateTicket();
  const updateMutation = useUpdateTicket();
  const deactivateMutation = useDeactivateTicket();

  const [modalOpened, setModalOpened] = useState(false);
  const [editingTicket, setEditingTicket] = useState<EventTicketViewResponse | null>(null);
  const [deleteTicketId, setDeleteTicketId] = useState<string | null>(null);

  const form = useForm({
    initialValues: {
      title: '',
      description: '',
      price: 0,
      quantityTotal: '' as number | '',
      requiresAccessCode: false,
      accessCode: '',
    },
    validate: {
      title: (value) => value.length < 3 ? 'Título muito curto' : null,
      price: (value) => 
        value < 0 ? 'O preço não pode ser negativo' :
        (value > 0 && value < 5) ? 'O valor mínimo é R$ 5,00 (ou 0 para gratuito)' : null,
      quantityTotal: (value) => (!value || value < 1) ? 'Quantidade inválida' : null,
      accessCode: (value, values) => values.requiresAccessCode && (!value || value.length < 3) ? 'Código de acesso muito curto' : null,
    }
  });

  const openCreateModal = () => {
    setEditingTicket(null);
    form.reset();
    setModalOpened(true);
  };

  const openEditModal = (ticket: EventTicketViewResponse) => {
    setEditingTicket(ticket);
    form.setValues({
      title: ticket.title,
      description: ticket.description || '',
      price: ticket.price,
      quantityTotal: ticket.quantityTotal || '',
      requiresAccessCode: ticket.requiresAccessCode,
      accessCode: '', // Normally we might not have access code returned for security, but we can set it if we update
    });
    setModalOpened(true);
  };

  const handleSubmit = (values: typeof form.values) => {
    const payload = {
      title: values.title,
      description: values.description || undefined,
      price: values.price,
      quantityTotal: Number(values.quantityTotal),
      requiresAccessCode: values.requiresAccessCode,
      accessCode: values.requiresAccessCode ? values.accessCode : undefined,
    };

    if (editingTicket) {
      updateMutation.mutate({ eventId, ticketId: editingTicket.id, request: payload }, {
        onSuccess: () => {
          notifications.show({ title: 'Sucesso', message: 'Lote atualizado com sucesso', color: 'green' });
          setModalOpened(false);
        },
        onError: () => notifications.show({ title: 'Erro', message: 'Falha ao atualizar lote', color: 'red' })
      });
    } else {
      createMutation.mutate({ eventId, request: payload }, {
        onSuccess: () => {
          notifications.show({ title: 'Sucesso', message: 'Lote criado com sucesso', color: 'green' });
          setModalOpened(false);
        },
        onError: () => notifications.show({ title: 'Erro', message: 'Falha ao criar lote', color: 'red' })
      });
    }
  };

  const confirmDelete = () => {
    if (!deleteTicketId) return;
    deactivateMutation.mutate({ eventId, ticketId: deleteTicketId }, {
      onSuccess: () => {
        notifications.show({ title: 'Sucesso', message: 'Lote inativado com sucesso', color: 'green' });
        setDeleteTicketId(null);
      },
      onError: () => {
        notifications.show({ title: 'Erro', message: 'Falha ao inativar lote', color: 'red' });
        setDeleteTicketId(null);
      }
    });
  };

  return (
    <div>
      <Group justify="space-between" mb="lg">
        <Title order={4} c="white">Lotes e Ingressos</Title>
        <Button leftSection={<IconPlus size={16} />} onClick={openCreateModal} size="sm">
          Novo Lote
        </Button>
      </Group>

      <Table highlightOnHover verticalSpacing="sm">
        <Table.Thead>
          <Table.Tr>
            <Table.Th>Título</Table.Th>
            <Table.Th>Preço</Table.Th>
            <Table.Th>Vendas / Total</Table.Th>
            <Table.Th>Restrito</Table.Th>
            <Table.Th>Status</Table.Th>
            <Table.Th ta="right">Ações</Table.Th>
          </Table.Tr>
        </Table.Thead>
        <Table.Tbody>
          {data.content.map((ticket) => (
            <Table.Tr key={ticket.id}>
              <Table.Td>
                <Text fw={500} c="white">{ticket.title}</Text>
                {ticket.description && <Text size="xs" c="dimmed" lineClamp={1}>{ticket.description}</Text>}
              </Table.Td>
              <Table.Td>
                {ticket.price === 0 ? (
                  <Badge color="green" variant="light">Gratuito</Badge>
                ) : (
                  <Text fw={500} c="white">
                    {new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(ticket.price)}
                  </Text>
                )}
              </Table.Td>
              <Table.Td>
                <Text size="sm">
                  <b>{ticket.quantitySold}</b> / {ticket.quantityTotal || 'Ilimitado'}
                </Text>
              </Table.Td>
              <Table.Td>
                {ticket.requiresAccessCode ? <Badge color="violet">Sim</Badge> : <Text size="sm" c="dimmed">Não</Text>}
              </Table.Td>
              <Table.Td>
                <Badge color={ticket.active ? 'blue' : 'gray'}>
                  {ticket.active ? 'Ativo' : 'Inativo'}
                </Badge>
              </Table.Td>
              <Table.Td ta="right">
                <Group gap={8} justify="flex-end">
                  <ActionIcon 
                    variant="light" 
                    color="orange"
                    onClick={() => ticket.active && openEditModal(ticket)}
                    title={ticket.active ? "Editar Lote" : "Lotes inativos não podem ser editados"}
                    disabled={!ticket.active}
                  >
                    <IconEdit size={18} />
                  </ActionIcon>
                  {ticket.active && (
                    <ActionIcon 
                      variant="light" 
                      color="red"
                      onClick={() => setDeleteTicketId(ticket.id)}
                      title="Inativar Lote"
                    >
                      <IconTrash size={18} />
                    </ActionIcon>
                  )}
                </Group>
              </Table.Td>
            </Table.Tr>
          ))}
          {data.content.length === 0 && (
            <Table.Tr>
              <Table.Td colSpan={6} ta="center">
                <Text c="dimmed">Nenhum lote criado ainda.</Text>
              </Table.Td>
            </Table.Tr>
          )}
        </Table.Tbody>
      </Table>

      {/* Delete Confirmation Modal */}
      <Modal opened={!!deleteTicketId} onClose={() => setDeleteTicketId(null)} title="Inativar Lote" centered>
        <Text size="sm" mb="lg">
          Tem certeza que deseja inativar este lote? Ele não ficará mais disponível para novas compras, mas compras existentes não serão afetadas.
        </Text>
        <Group justify="flex-end">
          <Button variant="default" onClick={() => setDeleteTicketId(null)}>Cancelar</Button>
          <Button color="red" onClick={confirmDelete} loading={deactivateMutation.isPending}>Inativar</Button>
        </Group>
      </Modal>

      {/* Create/Edit Modal */}
      <Modal 
        opened={modalOpened} 
        onClose={() => setModalOpened(false)} 
        title={editingTicket ? 'Editar Lote' : 'Novo Lote'} 
        centered
        size="lg"
      >
        <form onSubmit={form.onSubmit(handleSubmit)}>
          <TextInput
            label="Nome do Lote"
            placeholder="Ex: 1º Lote, Entrada Inteira"
            withAsterisk
            mb="md"
            {...form.getInputProps('title')}
          />
          <TextInput
            label="Descrição (Opcional)"
            placeholder="Ex: Dá direito a cadeira na área VIP"
            mb="md"
            {...form.getInputProps('description')}
          />
          <Group grow mb="md">
            <NumberInput
              label="Preço"
              placeholder="0.00 para gratuito"
              decimalSeparator=","
              thousandsSeparator="."
              prefix="R$ "
              min={0}
              decimalScale={2}
              withAsterisk
              {...form.getInputProps('price')}
            />
            <NumberInput
              label="Quantidade Disponível"
              placeholder="Ex: 100"
              min={1}
              withAsterisk
              {...form.getInputProps('quantityTotal')}
            />
          </Group>
          
          <Switch
            label="Exige Código de Acesso?"
            description="Marque se este lote for exclusivo para quem possui um código promocional ou de membro."
            mb={form.values.requiresAccessCode ? "sm" : "xl"}
            {...form.getInputProps('requiresAccessCode', { type: 'checkbox' })}
          />

          {form.values.requiresAccessCode && (
            <TextInput
              label="Código de Acesso"
              placeholder="Ex: MEMBRO100"
              withAsterisk
              mb="xl"
              {...form.getInputProps('accessCode')}
            />
          )}

          <Group justify="flex-end">
            <Button variant="default" onClick={() => setModalOpened(false)}>Cancelar</Button>
            <Button type="submit" loading={createMutation.isPending || updateMutation.isPending}>
              {editingTicket ? 'Salvar Alterações' : 'Criar Lote'}
            </Button>
          </Group>
        </form>
      </Modal>
    </div>
  );
};
