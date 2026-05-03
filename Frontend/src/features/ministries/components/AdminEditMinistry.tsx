import React, { useState, useEffect } from 'react';
import { TextInput, Textarea, Button, Group, Title, Paper, FileInput, Select, ActionIcon, Image } from '@mantine/core';
import { useForm } from '@mantine/form';
import { useNavigate } from '@tanstack/react-router';
import { notifications } from '@mantine/notifications';
import { useMinistry, useUpdateMinistry } from '../hooks/useMinistries';
import { useSuspenseQuery } from '@tanstack/react-query';
import { usersApi } from '@/features/users/api/usersApi';
import { IconArrowLeft } from '@tabler/icons-react';
import { Link } from '@tanstack/react-router';
import { MinistryCropModal } from './MinistryCropModal';

interface Props {
  ministryId: string;
}

export const AdminEditMinistry: React.FC<Props> = ({ ministryId }) => {
  const navigate = useNavigate();
  const { data: ministry } = useMinistry(ministryId);
  const updateMutation = useUpdateMinistry();
  
  const [file, setFile] = useState<File | null>(null);
  const [previewSrc, setPreviewSrc] = useState<string | null>(ministry?.imageUrl || null);
  const [cropModalOpened, setCropModalOpened] = useState(false);
  const [selectedImageSrc, setSelectedImageSrc] = useState<string | null>(null);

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
      name: ministry?.name || '',
      description: ministry?.description || '',
      leaderId: ministry?.leaderId || '',
    },
    validate: {
      name: (value) => value.length < 3 ? 'Nome muito curto' : null,
      description: (value) => value.length < 5 ? 'Descrição muito curta' : null,
      leaderId: (value) => !value ? 'Selecione um líder' : null,
    }
  });

  // Keep form updated if ministry data updates
  useEffect(() => {
    if (ministry) {
      form.setValues({
        name: ministry.name,
        description: ministry.description,
        leaderId: ministry.leaderId,
      });
      if (!file) {
        setPreviewSrc(ministry.imageUrl || null);
      }
    }
  }, [ministry, file]);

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
    updateMutation.mutate({ ministryId, request: values, file }, {
      onSuccess: () => {
        notifications.show({
          title: 'Sucesso',
          message: 'Ministério atualizado com sucesso!',
          color: 'green'
        });
        navigate({ to: '/admin/ministerios' });
      },
      onError: (err: any) => {
        notifications.show({
          title: 'Erro ao atualizar',
          message: err.payload?.message || 'Verifique os dados e tente novamente',
          color: 'red'
        });
      }
    });
  };

  return (
    <Paper p="md" radius="md" withBorder>
      <Group mb="lg">
        <ActionIcon component={Link as any} to={"/admin/ministerios" as any} variant="default" size="lg">
          <IconArrowLeft size={18} />
        </ActionIcon>
        <Title order={3}>Editar Ministério</Title>
      </Group>
      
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
          label="Nova Imagem (Opcional)"
          placeholder="Clique para selecionar e substituir a atual"
          accept="image/png,image/jpeg"
          mb="md"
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
          <Button type="submit" loading={updateMutation.isPending}>
            Salvar Alterações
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
