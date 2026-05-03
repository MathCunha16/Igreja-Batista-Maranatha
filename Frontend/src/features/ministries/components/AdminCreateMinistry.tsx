import React, { useState } from 'react';
import { TextInput, Textarea, Button, Group, Title, Paper, FileInput, Select, Image } from '@mantine/core';
import { useForm } from '@mantine/form';
import { useNavigate } from '@tanstack/react-router';
import { notifications } from '@mantine/notifications';
import { useCreateMinistry } from '../hooks/useMinistries';
import { useSuspenseQuery } from '@tanstack/react-query';
import { usersApi } from '@/features/users/api/usersApi';
import { MinistryCropModal } from './MinistryCropModal';

export const AdminCreateMinistry: React.FC = () => {
  const navigate = useNavigate();
  const createMutation = useCreateMinistry();
  
  const [file, setFile] = useState<File | null>(null);
  const [previewSrc, setPreviewSrc] = useState<string | null>(null);
  const [cropModalOpened, setCropModalOpened] = useState(false);
  const [selectedImageSrc, setSelectedImageSrc] = useState<string | null>(null);

  // We need to fetch users to allow selecting a leader
  const { data: usersData } = useSuspenseQuery({
    queryKey: ['users', 0, 1000],
    queryFn: () => usersApi.getAll(0, 1000)
  });

  const usersOptions = usersData?.content.map(u => ({
    value: u.id,
    label: u.fullName
  })) || [];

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
      onError: (err: any) => {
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
          minRows={4}
          {...form.getInputProps('description')}
        />
        
        <Select
          label="Líder do Ministério"
          placeholder="Selecione o líder"
          data={usersOptions}
          mb="md"
          withAsterisk
          searchable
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
