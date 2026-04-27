import { useState } from 'react';
import { createLazyFileRoute } from '@tanstack/react-router';
import { Title, Group, Button, Paper, Table, ActionIcon, Loader, Center, Modal, TextInput, Stack, Text, Pagination } from '@mantine/core';
import { IconPlus, IconEdit, IconTrash } from '@tabler/icons-react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useDisclosure } from '@mantine/hooks';
import { useForm } from '@mantine/form';
import { notifications } from '@mantine/notifications';
import { songsApi } from '@/features/songs/api/songsApi';
import type { SongResponse } from '@/features/songs/types';

export const Route = createLazyFileRoute('/admin/musicas/')({
  component: AdminMusicasPage,
});

function AdminMusicasPage() {
  const queryClient = useQueryClient();
  const [activePage, setActivePage] = useState(1);
  const [editingSong, setEditingSong] = useState<SongResponse | null>(null);
  
  const [opened, { open, close }] = useDisclosure(false);
  const [deleteModalOpened, { open: openDeleteModal, close: closeDeleteModal }] = useDisclosure(false);
  const [songToDelete, setSongToDelete] = useState<SongResponse | null>(null);

  const { data: pagedSongs, isLoading } = useQuery({
    queryKey: ['songs', activePage],
    queryFn: () => songsApi.getAll(activePage - 1, 10),
  });

  const form = useForm({
    initialValues: {
      title: '',
      artist: '',
    },
    validate: {
      title: (value) => (value.length < 2 ? 'O título deve ter no mínimo 2 caracteres' : null),
      artist: (value) => (value.length < 2 ? 'O artista deve ter no mínimo 2 caracteres' : null),
    },
  });

  const handleOpenCreate = () => {
    setEditingSong(null);
    form.reset();
    open();
  };

  const handleOpenEdit = (song: SongResponse) => {
    setEditingSong(song);
    form.setValues({
      title: song.title,
      artist: song.artist,
    });
    open();
  };

  const saveMutation = useMutation({
    mutationFn: (values: { title: string; artist: string }) => {
      if (editingSong) {
        return songsApi.update(editingSong.id, values);
      }
      return songsApi.create(values);
    },
    onSuccess: () => {
      notifications.show({
        title: 'Sucesso',
        message: `Música ${editingSong ? 'atualizada' : 'cadastrada'} com sucesso!`,
        color: 'green',
      });
      queryClient.invalidateQueries({ queryKey: ['songs'] });
      close();
    },
    onError: () => {
      notifications.show({
        title: 'Erro',
        message: `Não foi possível ${editingSong ? 'atualizar' : 'cadastrar'} a música.`,
        color: 'red',
      });
    },
  });

  const deleteMutation = useMutation({
    mutationFn: songsApi.delete,
    onSuccess: () => {
      notifications.show({
        title: 'Sucesso',
        message: 'Música removida com sucesso!',
        color: 'green',
      });
      queryClient.invalidateQueries({ queryKey: ['songs'] });
      closeDeleteModal();
    },
    onError: () => {
      notifications.show({
        title: 'Erro',
        message: 'Não foi possível remover a música. Ela pode estar associada a um culto.',
        color: 'red',
      });
    },
  });

  const handleDeleteClick = (song: SongResponse) => {
    setSongToDelete(song);
    openDeleteModal();
  };

  return (
    <>
      <Group justify="space-between" mb="xl">
        <Title order={2}>Gerenciar Músicas</Title>
        <Button leftSection={<IconPlus size={16} />} color="vibe-purple" onClick={handleOpenCreate}>
          Nova Música
        </Button>
      </Group>

      <Paper withBorder p="md" radius="md" bg="dark.8" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
        {isLoading ? (
          <Center py="xl">
            <Loader color="vibe-purple" />
          </Center>
        ) : !pagedSongs || pagedSongs.content.length === 0 ? (
          <Center py="xl">
            <Text c="dimmed">Nenhuma música cadastrada ainda.</Text>
          </Center>
        ) : (
          <>
            <Table.ScrollContainer minWidth={500}>
              <Table verticalSpacing="sm">
                <Table.Thead>
                  <Table.Tr>
                    <Table.Th>Título</Table.Th>
                    <Table.Th>Artista/Banda</Table.Th>
                    <Table.Th style={{ width: 100 }} ta="right">Ações</Table.Th>
                  </Table.Tr>
                </Table.Thead>
                <Table.Tbody>
                  {pagedSongs.content.map((song) => (
                    <Table.Tr key={song.id}>
                      <Table.Td fw={500}>{song.title}</Table.Td>
                      <Table.Td>{song.artist}</Table.Td>
                      <Table.Td>
                        <Group gap="xs" justify="flex-end">
                          <ActionIcon variant="subtle" color="blue" onClick={() => handleOpenEdit(song)}>
                            <IconEdit size={16} />
                          </ActionIcon>
                          <ActionIcon
                            variant="subtle"
                            color="red"
                            onClick={() => handleDeleteClick(song)}
                            loading={deleteMutation.isPending && songToDelete?.id === song.id}
                          >
                            <IconTrash size={16} />
                          </ActionIcon>
                        </Group>
                      </Table.Td>
                    </Table.Tr>
                  ))}
                </Table.Tbody>
              </Table>
            </Table.ScrollContainer>

            {pagedSongs.page.totalPages > 1 && (
              <Group justify="flex-end" mt="md">
                <Pagination
                  total={pagedSongs.page.totalPages}
                  value={activePage}
                  onChange={setActivePage}
                  color="vibe-purple"
                />
              </Group>
            )}
          </>
        )}
      </Paper>

      <Modal 
        opened={opened} 
        onClose={close} 
        title={<Text fw={600} size="lg">{editingSong ? 'Editar Música' : 'Nova Música'}</Text>}
      >
        <form onSubmit={form.onSubmit((values) => saveMutation.mutate(values))}>
          <Stack gap="md">
            <TextInput
              required
              label="Título"
              placeholder="Ex: Raridade"
              {...form.getInputProps('title')}
              data-autofocus
            />
            <TextInput
              required
              label="Artista/Banda"
              placeholder="Ex: Anderson Freire"
              {...form.getInputProps('artist')}
            />
            
            <Group justify="flex-end" mt="md">
              <Button variant="subtle" color="gray" onClick={close}>Cancelar</Button>
              <Button type="submit" color="vibe-purple" loading={saveMutation.isPending}>
                {editingSong ? 'Salvar Alterações' : 'Cadastrar'}
              </Button>
            </Group>
          </Stack>
        </form>
      </Modal>

      <Modal 
        opened={deleteModalOpened} 
        onClose={closeDeleteModal} 
        title={<Text fw={600} size="lg" c="red">Confirmar Exclusão</Text>}
        centered
      >
        <Text>
          Tem certeza que deseja remover a música <b>"{songToDelete?.title}"</b>? Essa ação não pode ser desfeita.
        </Text>
        <Group justify="flex-end" mt="xl">
          <Button variant="subtle" color="gray" onClick={closeDeleteModal} disabled={deleteMutation.isPending}>
            Cancelar
          </Button>
          <Button 
            color="red" 
            onClick={() => songToDelete && deleteMutation.mutate(songToDelete.id)} 
            loading={deleteMutation.isPending}
          >
            Remover
          </Button>
        </Group>
      </Modal>
    </>
  );
}
