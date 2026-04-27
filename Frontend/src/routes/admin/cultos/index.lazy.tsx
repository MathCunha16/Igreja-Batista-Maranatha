import { createLazyFileRoute, Link } from '@tanstack/react-router';
import { Title, Group, Button, Table, ActionIcon, Text, Badge, Center, Loader } from '@mantine/core';
import { IconPlus, IconEdit, IconTrash, IconMusic } from '@tabler/icons-react';
import { Suspense } from 'react';
import { useCultos } from '@/features/cultos/hooks/useCultos';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { cultosApi } from '@/features/cultos/api/cultosApi';
import { notifications } from '@mantine/notifications';

export const Route = createLazyFileRoute('/admin/cultos/')({
  component: AdminCultosPage,
});

function AdminCultosPage() {
  return (
    <div>
      <Group justify="space-between" mb="xl">
        <Title order={2} c="white">Gerenciar Cultos</Title>
        <Button 
          component={Link as any} 
          to="/admin/cultos/novo" 
          leftSection={<IconPlus size={16} />} 
          color="vibe-purple"
        >
          Novo Culto
        </Button>
      </Group>

      <Suspense fallback={<Center py="xl"><Loader color="vibe-purple" /></Center>}>
        <CultosTable />
      </Suspense>
    </div>
  );
}

function CultosTable() {
  const { data } = useCultos(0, 50); // Fetching 50 for admin table to simplify pagination for now
  const queryClient = useQueryClient();

  const deleteMutation = useMutation({
    mutationFn: cultosApi.delete,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["cultos"] });
      notifications.show({
        title: 'Sucesso',
        message: 'Culto excluído com sucesso.',
        color: 'green',
      });
    },
    onError: () => {
      notifications.show({
        title: 'Erro',
        message: 'Não foi possível excluir o culto.',
        color: 'red',
      });
    }
  });

  const handleDelete = (id: string) => {
    if (window.confirm('Tem certeza que deseja excluir este culto? Essa ação não pode ser desfeita.')) {
      deleteMutation.mutate(id);
    }
  };

  const rows = data.content.map((culto) => (
    <Table.Tr key={culto.id}>
      <Table.Td>
        <Text fw={500}>{culto.title}</Text>
      </Table.Td>
      <Table.Td>
        {new Date(culto.date).toLocaleDateString('pt-BR')}
      </Table.Td>
      <Table.Td>{culto.preacherName}</Table.Td>
      <Table.Td>
        {culto.setList.length > 0 ? (
          <Badge color="vibe-purple" variant="light" leftSection={<IconMusic size={12} />}>
            {culto.setList.length} músicas
          </Badge>
        ) : (
          <Text size="sm" c="dimmed">-</Text>
        )}
      </Table.Td>
      <Table.Td>
        <Group gap="xs" justify="flex-end">
          <ActionIcon 
            component={Link as any}
            to={`/admin/cultos/${culto.id}/editar`}
            variant="light" 
            color="blue" 
            title="Editar Culto"
          >
            <IconEdit size={16} />
          </ActionIcon>
          <ActionIcon 
            variant="light" 
            color="red" 
            onClick={() => handleDelete(culto.id)}
            loading={deleteMutation.isPending}
            title="Excluir Culto"
          >
            <IconTrash size={16} />
          </ActionIcon>
        </Group>
      </Table.Td>
    </Table.Tr>
  ));

  return (
    <Table.ScrollContainer minWidth={800}>
      <Table verticalSpacing="sm" bg="dark.7" style={{ borderRadius: 'var(--mantine-radius-md)' }}>
        <Table.Thead>
          <Table.Tr>
            <Table.Th>Título</Table.Th>
            <Table.Th>Data</Table.Th>
            <Table.Th>Preletor</Table.Th>
            <Table.Th>Setlist</Table.Th>
            <Table.Th style={{ textAlign: 'right' }}>Ações</Table.Th>
          </Table.Tr>
        </Table.Thead>
        <Table.Tbody>
          {rows.length > 0 ? rows : (
            <Table.Tr>
              <Table.Td colSpan={5}>
                <Text c="dimmed" ta="center" py="md">Nenhum culto encontrado.</Text>
              </Table.Td>
            </Table.Tr>
          )}
        </Table.Tbody>
      </Table>
    </Table.ScrollContainer>
  );
}
