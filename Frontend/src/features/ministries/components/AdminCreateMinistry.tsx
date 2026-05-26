import React, { useState, useMemo } from 'react';
import { TextInput, Textarea, Button, Group, Title, Paper, FileInput, Select, Image, Avatar, Text, Loader } from '@mantine/core';
import { useForm } from '@mantine/form';
import { useDebouncedValue } from '@mantine/hooks';
import { useNavigate } from '@tanstack/react-router';
import { notifications } from '@mantine/notifications';
import { useCreateMinistry } from '../hooks/useMinistries';
import { useQuery } from '@tanstack/react-query';
import { usersApi } from '@/features/users/api/usersApi';
import { MinistryCropModal } from './MinistryCropModal';

export const AdminCreateMinistry: React.FC = () => {
  const navigate = useNavigate();
  const createMutation = useCreateMinistry();
  
  const [file, setFile] = useState<File | null>(null);
  const [previewSrc, setPreviewSrc] = useState<string | null>(null);
  const [cropModalOpened, setCropModalOpened] = useState(false);
  const [selectedImageSrc, setSelectedImageSrc] = useState<string | null>(null);

  const [search, setSearch] = useState('');
  const [debouncedSearch] = useDebouncedValue(search, 300);

  // Fetch users based on search
  const { data: searchResults, isLoading: isSearching } = useQuery({
    queryKey: ['users-search', debouncedSearch],
    queryFn: () => usersApi.search(debouncedSearch, 0, 20),
    enabled: debouncedSearch.length > 0,
  });

  const usersOptions = useMemo(() => {
    return (searchResults?.content || []).map(u => ({
      value: u.id,
      label: u.fullName
    }));
  }, [searchResults]);

  const form = useForm({
    initialValues: {
      name: '',
      description: '',
      leaderId: '',
    },
    validate: {
      name: (value) => value.length < 3 ? 'Nome muito curto' : null,
      description: (value) => value.length < 5 ? 'Descrição muito curta' : null,
      leaderId: (value) => !value ? 'Selecione um líder' : null,
    }
  });

  const handleFileSelect = (selectedFile: File | null) => {
    if (selectedFile) {
      const imageUrl = URL.createObjectURL(selectedFile);
      setSelectedImageSrc(imageUrl);
      setCropModalOpened(true);
    }
  };

  const handleCropConfirm = (croppedFile: File) => {
    setFile(croppedFile);
    setPreviewSrc(URL.createObjectURL(croppedFile));
    setCropModalOpened(false);
  };

  const handleSubmit = (values: typeof form.values) => {
    if (!file) {
      notifications.show({
        title: 'Erro',
        message: 'A imagem do ministério é obrigatória',
        color: 'red'
      });
      return;
    }

    createMutation.mutate({ request: values, file }, {
      onSuccess: () => {
        notifications.show({
          title: 'Sucesso',
          message: 'Ministério criado com sucesso!',
          color: 'green'
        });
        navigate({ to: '/admin/ministerios' });
      },
      onError: (err: Error & { payload?: { message?: string } }) => {
        notifications.show({
          title: 'Erro ao criar',
          message: err.payload?.message || 'Verifique os dados e tente novamente',
          color: 'red'
        });
      }
    });
  };

  return (
    <Paper p="md" radius="md" withBorder>
      <Title order={3} mb="lg">Criar Novo Ministério</Title>
      
      <form onSubmit={form.onSubmit(handleSubmit)}>
        <TextInput
          label="Nome do Ministério"
          placeholder="Ex: Ministério de Louvor"
          mb="md"
          withAsterisk
          {...form.getInputProps('name')}
        />
        
        <Textarea
          label="Descrição"
          placeholder="Descreva o propósito do ministério"
          mb="md"
          withAsterisk
          autosize
          minRows={4}
          {...form.getInputProps('description')}
        />
        
        <Select
          label="Líder do Ministério"
          placeholder="Digite para buscar o líder..."
          data={usersOptions}
          mb="md"
          withAsterisk
          searchable
          searchValue={search}
          onSearchChange={setSearch}
          rightSection={isSearching ? <Loader size="xs" /> : null}
          nothingFoundMessage={search.length > 0 ? "Nenhum usuário encontrado" : "Digite para buscar..."}
          filter={({ options }) => options} 
          renderOption={({ option }) => {
            const user = searchResults?.content.find(u => u.id === option.value);
            return (
              <Group gap="sm">
                <Avatar src={user?.profileImageUrl} size="sm" radius="xl" />
                <Text size="sm">{option.label}</Text>
              </Group>
            );
          }}
          {...form.getInputProps('leaderId')}
        />
        
        <FileInput
          label="Imagem (Capa)"
          placeholder="Clique para selecionar"
          accept="image/png,image/jpeg"
          mb="md"
          withAsterisk
          onChange={handleFileSelect}
        />

        {previewSrc && (
          <Image 
            src={previewSrc} 
            radius="md" 
            h={200} 
            w="auto" 
            fit="cover" 
            mb="xl" 
            style={{ border: '1px solid var(--mantine-color-dark-4)' }} 
          />
        )}
        
        <Group justify="flex-end">
          <Button variant="subtle" onClick={() => navigate({ to: '/admin/ministerios' })}>
            Cancelar
          </Button>
          <Button type="submit" loading={createMutation.isPending}>
            Salvar
          </Button>
        </Group>
      </form>

      {selectedImageSrc && (
        <MinistryCropModal
          opened={cropModalOpened}
          imageSrc={selectedImageSrc}
          onClose={() => setCropModalOpened(false)}
          onConfirm={handleCropConfirm}
        />
      )}
    </Paper>
  );
};
