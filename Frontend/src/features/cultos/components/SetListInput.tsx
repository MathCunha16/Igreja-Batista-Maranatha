import { useState } from "react";
import { Stack, Group, Text, ActionIcon, Button, Modal, TextInput, Paper, Divider, Loader } from "@mantine/core";
import { IconTrash, IconPlus, IconSearch, IconMusic, IconGripVertical } from "@tabler/icons-react";
import { DragDropContext, Droppable, Draggable } from "@hello-pangea/dnd";
import type { DropResult } from "@hello-pangea/dnd";
import { useDisclosure } from "@mantine/hooks";
import { useForm } from "@mantine/form";
import { useMutation, useQuery } from "@tanstack/react-query";
import { songsApi } from "@/features/songs/api/songsApi";
import { notifications } from "@mantine/notifications";
import type { SongResponse } from "@/features/songs/types";
import { useDebouncedValue } from "@mantine/hooks";

export interface SetListItemLocal {
  songId: string;
  title: string;
  artist: string;
  position: number;
}

interface SetListInputProps {
  value: SetListItemLocal[];
  onChange: (value: SetListItemLocal[]) => void;
}

export function SetListInput({ value, onChange }: SetListInputProps) {
  const [searchModalOpened, { open: openSearch, close: closeSearch }] = useDisclosure(false);
  const [createModalOpened, { open: openCreate, close: closeCreate }] = useDisclosure(false);
  
  const [searchQuery, setSearchQuery] = useState("");
  const [debouncedQuery] = useDebouncedValue(searchQuery, 300);

  const createForm = useForm({
    initialValues: { title: "", artist: "" },
    validate: {
      title: (v) => (v.length < 2 ? "Título obrigatório" : null),
      artist: (v) => (v.length < 2 ? "Artista/Cantor obrigatório" : null),
    },
  });

  const { data: searchResults, isFetching } = useQuery({
    queryKey: ["songs", "search", debouncedQuery],
    queryFn: () => {
      if (debouncedQuery.length > 1) {
        return songsApi.search(debouncedQuery, 0, 10);
      }
      return songsApi.getAll(0, 10);
    },
  });

  const createSongMutation = useMutation({
    mutationFn: songsApi.create,
    onSuccess: (newSong) => {
      handleAddSong(newSong);
      closeCreate();
      createForm.reset();
      notifications.show({ title: "Sucesso", message: "Música adicionada ao setlist!", color: "green" });
    },
    onError: () => {
      notifications.show({ title: "Erro", message: "Não foi possível criar a música", color: "red" });
    }
  });

  const handleAddSong = (song: SongResponse) => {
    // Avoid duplicates
    if (value.some(s => s.songId === song.id)) {
      notifications.show({ title: "Aviso", message: "Esta música já está no setlist", color: "orange" });
      return;
    }
    const newItem: SetListItemLocal = {
      songId: song.id,
      title: song.title,
      artist: song.artist,
      position: value.length + 1,
    };
    onChange([...value, newItem]);
    closeSearch();
  };

  const handleRemoveSong = (songId: string) => {
    const updated = value
      .filter((s) => s.songId !== songId)
      .sort((a, b) => a.position - b.position)
      .map((s, idx) => ({ ...s, position: idx + 1 })); // Recalculate positions
    onChange(updated);
  };

  const handleDragEnd = (result: DropResult) => {
    if (!result.destination) return;

    const sourceIndex = result.source.index;
    const destinationIndex = result.destination.index;

    if (sourceIndex === destinationIndex) return;

    const newItems = [...value].sort((a, b) => a.position - b.position);
    const [reorderedItem] = newItems.splice(sourceIndex, 1);
    newItems.splice(destinationIndex, 0, reorderedItem);

    const updatedPositions = newItems.map((item, index) => ({
      ...item,
      position: index + 1
    }));

    onChange(updatedPositions);
  };

  return (
    <Paper withBorder p="md" radius="md" bg="dark.8" style={{ borderColor: "var(--mantine-color-dark-6)" }}>
      <Group justify="space-between" mb="md">
        <Group gap="xs">
          <IconMusic size={20} color="var(--mantine-color-vibe-purple-4)" />
          <Text fw={600} size="lg">Setlist do Culto</Text>
        </Group>
        <Button size="sm" variant="light" color="vibe-purple" leftSection={<IconPlus size={14} />} onClick={openSearch}>
          Adicionar Música
        </Button>
      </Group>

      {value.length === 0 ? (
        <Text c="dimmed" size="sm" ta="center" py="xl">Nenhuma música adicionada ao setlist ainda.</Text>
      ) : (
        <DragDropContext onDragEnd={handleDragEnd}>
          <Droppable droppableId="setlist">
            {(provided) => (
              <Stack gap="xs" {...provided.droppableProps} ref={provided.innerRef}>
                {[...value].sort((a, b) => a.position - b.position).map((item, index) => (
                  <Draggable key={item.songId} draggableId={item.songId} index={index}>
                    {(provided, snapshot) => (
                      <Group 
                        ref={provided.innerRef}
                        {...provided.draggableProps}
                        justify="space-between" 
                        p="sm" 
                        style={{ 
                          ...provided.draggableProps.style,
                          border: "1px solid var(--mantine-color-dark-6)", 
                          borderRadius: "var(--mantine-radius-sm)",
                          backgroundColor: snapshot.isDragging ? 'var(--mantine-color-dark-7)' : 'transparent',
                          boxShadow: snapshot.isDragging ? '0 4px 12px rgba(0,0,0,0.5)' : 'none'
                        }}
                      >
                        <Group gap="sm">
                          <div {...provided.dragHandleProps} style={{ display: 'flex', alignItems: 'center', cursor: 'grab' }}>
                            <IconGripVertical size={16} color="var(--mantine-color-dark-3)" />
                          </div>
                          <Text fw={700} c="dimmed" w={20}>{item.position}.</Text>
                          <div>
                            <Text fw={500} size="sm">{item.title}</Text>
                            <Text size="xs" c="dimmed">{item.artist}</Text>
                          </div>
                        </Group>
                        <ActionIcon color="red" variant="subtle" onClick={() => handleRemoveSong(item.songId)}>
                          <IconTrash size={16} />
                        </ActionIcon>
                      </Group>
                    )}
                  </Draggable>
                ))}
                {provided.placeholder}
              </Stack>
            )}
          </Droppable>
        </DragDropContext>
      )}

      {/* Modal to Search Songs */}
      <Modal opened={searchModalOpened} onClose={closeSearch} title="Adicionar Música" size="lg">
        <TextInput
          placeholder="Buscar por título ou artista..."
          leftSection={<IconSearch size={16} />}
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.currentTarget.value)}
          mb="md"
          data-autofocus
        />
        
        <Stack gap="xs" style={{ minHeight: 200 }}>
          {isFetching ? (
            <Text ta="center" mt="md" c="dimmed"><Loader size="sm" type="dots" /></Text>
          ) : searchResults?.content && searchResults.content.length > 0 ? (
            searchResults.content.map((song) => (
              <Group key={song.id} justify="space-between" p="sm" style={{ border: "1px solid var(--mantine-color-dark-6)", borderRadius: "var(--mantine-radius-sm)", cursor: 'pointer' }} onClick={() => handleAddSong(song)}>
                <div>
                  <Text fw={500}>{song.title}</Text>
                  <Text size="xs" c="dimmed">{song.artist}</Text>
                </div>
                <Button size="xs" variant="light">Adicionar</Button>
              </Group>
            ))
          ) : debouncedQuery.length > 1 ? (
            <Text ta="center" mt="md" c="dimmed">Nenhuma música encontrada para "{searchQuery}".</Text>
          ) : (
            <Text ta="center" mt="md" c="dimmed">Nenhuma música cadastrada no sistema ainda.</Text>
          )}
        </Stack>

        <Divider my="md" />
        <Group justify="center">
          <Text size="sm" c="dimmed">Não encontrou a música?</Text>
          <Button variant="subtle" color="vibe-purple" size="sm" onClick={() => { closeSearch(); openCreate(); }}>
            Cadastrar Nova Música
          </Button>
        </Group>
      </Modal>

      {/* Modal to Create Song */}
      <Modal opened={createModalOpened} onClose={closeCreate} title="Cadastrar Nova Música">
        <form onSubmit={(e) => { e.stopPropagation(); createForm.onSubmit((vals) => createSongMutation.mutate(vals))(e); }}>
          <Stack gap="md">
            <TextInput required label="Título" placeholder="Ex: Raridade" {...createForm.getInputProps("title")} data-autofocus />
            <TextInput required label="Artista / Banda" placeholder="Ex: Anderson Freire" {...createForm.getInputProps("artist")} />
            <Group justify="flex-end" mt="md">
              <Button variant="subtle" color="gray" onClick={closeCreate}>Cancelar</Button>
              <Button type="submit" color="vibe-purple" loading={createSongMutation.isPending}>Salvar e Adicionar</Button>
            </Group>
          </Stack>
        </form>
      </Modal>

    </Paper>
  );
}
