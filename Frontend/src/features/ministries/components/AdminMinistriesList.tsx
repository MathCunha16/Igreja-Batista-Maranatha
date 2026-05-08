import React, { useState } from 'react';
import { Table, Button, Group, Title, ActionIcon, Avatar, Text, Modal } from '@mantine/core';
import { IconPlus, IconUsers, IconEdit, IconTrash } from '@tabler/icons-react';
import { Link, useNavigate } from '@tanstack/react-router';
import { useMinistries, useDeleteMinistry } from '../hooks/useMinistries';
import { notifications } from '@mantine/notifications';

export const AdminMinistriesList: React.FC = () => {
  const { data } = useMinistries(0, 100);
  const navigate = useNavigate();
  const deleteMutation = useDeleteMinistry();
  const [deleteId, setDeleteId] = useState<string | null>(null);

  const handleRowClick = (ministryId: string) => {
    navigate({ to: "/admin/ministerios/$ministryId/membros" as "/", params: { ministryId } as Record<string, string> });
  };

  const confirmDelete = () => {
    if (!deleteId) return;
    deleteMutation.mutate(deleteId, {
      onSuccess: () => {
        notifications.show({ title: 'Sucesso', message: 'Ministério removido', color: 'green' });
        setDeleteId(null);
      },
      onError: () => {
        notifications.show({ title: 'Erro', message: 'Falha ao remover ministério', color: 'red' });
        setDeleteId(null);
      }
    });
  };

  return (
    <div>
      <Group justify="space-between" mb="lg">
        <Title order={2}>Ministérios</Title>
        <Button 
          component={Link as unknown as undefined} 
          to="/admin/ministerios/novo" 
          leftSection={<IconPlus size={16} />}
        >
          Novo Ministério
        </Button>
      </Group>

      <Table highlightOnHover verticalSpacing="sm">
        <Table.Thead>
          <Table.Tr>
            <Table.Th>Ministério</Table.Th>
            <Table.Th>Data de Criação</Table.Th>
            <Table.Th ta="right">Ações</Table.Th>
          </Table.Tr>
        </Table.Thead>
        <Table.Tbody>
          {data.content.map((ministry) => (
            <Table.Tr 
              key={ministry.id} 
              onClick={() => handleRowClick(ministry.id)}
              style={{ cursor: 'pointer' }}
            >
              <Table.Td>
                <Group gap="sm">
                  <Avatar src={ministry.imageUrl} radius="xl" />
                  <div>
                    <Text fw={500}>{ministry.name}</Text>
                  </div>
                </Group>
              </Table.Td>
              <Table.Td>
                {new Date(ministry.createdAt).toLocaleDateString()}
              </Table.Td>
              <Table.Td ta="right">
                <Group gap={8} justify="flex-end">
                  <ActionIcon 
                    variant="light" 
                    color="blue"
                    onClick={(e) => {
                      e.stopPropagation();
                      navigate({ to: "/admin/ministerios/$ministryId/membros" as "/", params: { ministryId: ministry.id } as Record<string, string> });
                    }}
                    title="Gerenciar Membros"
                  >
                    <IconUsers size={18} />
                  </ActionIcon>
                  <ActionIcon 
                    variant="light" 
                    color="orange"
                    onClick={(e) => {
                      e.stopPropagation();
                      navigate({ to: "/admin/ministerios/$ministryId/editar" as "/", params: { ministryId: ministry.id } as Record<string, string> });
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
                      setDeleteId(ministry.id);
                    }}
                    title="Deletar"
                  >
                    <IconTrash size={18} />
                  </ActionIcon>
                </Group>
              </Table.Td>
            </Table.Tr>
          ))}
          {data.content.length === 0 && (
            <Table.Tr>
              <Table.Td colSpan={3} ta="center">
                <Text c="dimmed">Nenhum ministério cadastrado.</Text>
              </Table.Td>
            </Table.Tr>
          )}
        </Table.Tbody>
      </Table>

      <Modal opened={!!deleteId} onClose={() => setDeleteId(null)} title="Confirmar Exclusão" centered>
        <Text size="sm" mb="lg">
          Tem certeza que deseja remover este ministério? Esta ação não pode ser desfeita.
        </Text>
        <Group justify="flex-end">
          <Button variant="default" onClick={() => setDeleteId(null)}>Cancelar</Button>
          <Button color="red" onClick={confirmDelete} loading={deleteMutation.isPending}>Remover</Button>
        </Group>
      </Modal>
    </div>
  );
};
