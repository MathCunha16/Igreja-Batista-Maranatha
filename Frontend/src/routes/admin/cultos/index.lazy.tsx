import { createLazyFileRoute, useNavigate } from '@tanstack/react-router';
import { Title, Group, Button, Table, ActionIcon, Text, Center, Loader, Modal, Checkbox, Stack, Paper } from '@mantine/core';
import { IconPlus, IconEdit, IconTrash, IconAlertTriangle, IconSearch } from '@tabler/icons-react';
import { Suspense, useState } from 'react';
import { useCultos } from '@/features/cultos/hooks/useCultos';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { cultosApi } from '@/features/cultos/api/cultosApi';
import { notifications } from '@mantine/notifications';
import { useDisclosure, useDebouncedValue } from '@mantine/hooks';
import { TextInput } from '@mantine/core';

export const Route = createLazyFileRoute('/admin/cultos/')({
  component: AdminCultosPage,
});

function AdminCultosPage() {
  const navigate = useNavigate();
  return (
    <div>
      <Group justify="space-between" mb="xl">
        <Title order={2} c="white">Gerenciar Cultos</Title>
        <Button 
          leftSection={<IconPlus size={16} />} 
          color="vibe-purple"
          onClick={() => navigate({ to: '/admin/cultos/novo' })}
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
  const navigate = useNavigate();
  const [searchQuery, setSearchQuery] = useState("");
  const [debouncedQuery] = useDebouncedValue(searchQuery, 300);

  const { data, isLoading } = useCultos(0, 50, debouncedQuery);
  const queryClient = useQueryClient();

  const [deleteModalOpened, { open: openDeleteModal, close: closeDeleteModal }] = useDisclosure(false);
  const [selectedCultoId, setSelectedCultoId] = useState<string | null>(null);
  const [deleteAlbum, setDeleteAlbum] = useState(false);

  // Fetch full details of the culto when selected to check if it has a linked album
  const { data: selectedCultoDetails, isFetching: isFetchingDetails } = useQuery({
    queryKey: ['culto', selectedCultoId],
    queryFn: () => cultosApi.getById(selectedCultoId!),
    enabled: !!selectedCultoId,
  });

  const handleDeleteModalClose = () => {
    closeDeleteModal();
    setSelectedCultoId(null);
    setDeleteAlbum(false);
  };

  const deleteMutation = useMutation({
    mutationFn: () => cultosApi.delete(selectedCultoId!, deleteAlbum),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["cultos"] });
      notifications.show({
        title: 'Sucesso',
        message: 'Culto excluído com sucesso.',
        color: 'green',
      });
      closeDeleteModal();
    },
    onError: () => {
      notifications.show({
        title: 'Erro',
        message: 'Não foi possível excluir o culto.',
        color: 'red',
      });
    }
  });

  const handleDeleteClick = (id: string) => {
    setSelectedCultoId(id);
    openDeleteModal();
  };

  // Guard while data is loading - placed after all hooks
  if (isLoading) {
    return <Center py="xl"><Loader color="vibe-purple" /></Center>;
  }

  const rows = (data?.content ?? []).map((culto) => (
    <Table.Tr key={culto.id}>
      <Table.Td>
        <Text fw={500}>{culto.title}</Text>
      </Table.Td>
      <Table.Td>
        {new Date(culto.date).toLocaleDateString('pt-BR')}
      </Table.Td>
      <Table.Td>{culto.preacherName}</Table.Td>
      <Table.Td>
        <Group gap="xs" justify="flex-end">
          <ActionIcon 
            variant="light" 
            color="blue" 
            title="Editar Culto"
            onClick={() => navigate({ to: '/admin/cultos/$cultoId/editar', params: { cultoId: culto.id } })}
          >
            <IconEdit size={16} />
          </ActionIcon>
          <ActionIcon 
            variant="light" 
            color="red" 
            onClick={() => handleDeleteClick(culto.id)}
            title="Excluir Culto"
          >
            <IconTrash size={16} />
          </ActionIcon>
        </Group>
      </Table.Td>
    </Table.Tr>
  ));

  return (
    <>
      <Group mb="md" justify="flex-start">
        <TextInput
          placeholder="Buscar cultos por título, preletor..."
          leftSection={<IconSearch size={16} />}
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.currentTarget.value)}
          w={{ base: '100%', sm: 300 }}
        />
      </Group>

      <Table.ScrollContainer minWidth={800}>
        <Table verticalSpacing="sm" bg="dark.7" style={{ borderRadius: 'var(--mantine-radius-md)' }}>
          <Table.Thead>
            <Table.Tr>
              <Table.Th>Título</Table.Th>
              <Table.Th>Data</Table.Th>
              <Table.Th>Preletor</Table.Th>
              <Table.Th style={{ textAlign: 'right' }}>Ações</Table.Th>
            </Table.Tr>
          </Table.Thead>
          <Table.Tbody>
            {rows.length > 0 ? rows : (
              <Table.Tr>
                <Table.Td colSpan={4}>
                  <Text c="dimmed" ta="center" py="md">Nenhum culto encontrado.</Text>
                </Table.Td>
              </Table.Tr>
            )}
          </Table.Tbody>
        </Table>
      </Table.ScrollContainer>

      {/* Modern Confirmation Modal */}
      <Modal
        opened={deleteModalOpened}
        onClose={handleDeleteModalClose}
        title={
          <Group gap="xs" c="red">
            <IconAlertTriangle size={24} />
            <Text fw={700} size="lg">Confirmação Crítica</Text>
          </Group>
        }
        centered
        overlayProps={{ backgroundOpacity: 0.55, blur: 3 }}
      >
        <Stack gap="md">
          <Text>
            Você está prestes a excluir este culto. Essa ação <b>não pode ser desfeita</b> e removerá todas as referências associadas a ele.
          </Text>

          {isFetchingDetails ? (
            <Center py="sm">
              <Loader size="sm" color="red" />
            </Center>
          ) : (
            !!selectedCultoDetails?.linkedAlbumId && (
              <Paper p="sm" bg="dark.6" withBorder style={{ borderColor: 'var(--mantine-color-dark-4)' }}>
                <Checkbox
                  color="red"
                  label="Desejo apagar também o álbum de fotos vinculado a este culto"
                  description="Se marcado, o álbum e todas as suas fotos serão excluídos permanentemente."
                  checked={deleteAlbum}
                  onChange={(event) => setDeleteAlbum(event.currentTarget.checked)}
                />
              </Paper>
            )
          )}

          <Group justify="flex-end" mt="md">
            <Button variant="subtle" color="gray" onClick={handleDeleteModalClose}>
              Cancelar
            </Button>
            <Button
              color="red"
              onClick={() => deleteMutation.mutate()}
              loading={deleteMutation.isPending}
              disabled={isFetchingDetails}
            >
              Excluir Culto Definitivamente
            </Button>
          </Group>
        </Stack>
      </Modal>
    </>
  );
}
