import React, { useState } from 'react';
import { TextInput, Textarea, Button, Group, Title, Paper, FileInput, Image } from '@mantine/core';
import { useForm } from '@mantine/form';
import { useNavigate } from '@tanstack/react-router';
import { notifications } from '@mantine/notifications';
import { useCreateEvent } from '../hooks/useEvents';
import { EventCropModal } from './EventCropModal';

export const AdminCreateEvent: React.FC = () => {
  const navigate = useNavigate();
  const createMutation = useCreateEvent();
  
  const [file, setFile] = useState<File | null>(null);
  const [previewSrc, setPreviewSrc] = useState<string | null>(null);
  const [cropModalOpened, setCropModalOpened] = useState(false);
  const [selectedImageSrc, setSelectedImageSrc] = useState<string | null>(null);

  const form = useForm({
    initialValues: {
      title: '',
      description: '',
      location: '',
      startDate: '',
      endDate: '',
    },
    validate: {
      title: (value) => value.length < 3 ? 'Título muito curto' : null,
      description: (value) => value.length < 5 ? 'Descrição muito curta' : null,
      location: (value) => value.length < 5 ? 'Local muito curto' : null,
      startDate: (value) => !value ? 'Data de início é obrigatória' : null,
      endDate: (value) => !value ? 'Data de término é obrigatória' : null,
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
        message: 'A imagem do evento é obrigatória',
        color: 'red'
      });
      return;
    }

    const formatLocalDatetime = (val: string) => {
      if (val && val.length === 16) {
        return `${val}:00`;
      }
      return val;
    };

    // Send local date-time without timezone conversion to match LocalDateTime backend expectation
    const payload = {
      ...values,
      startDate: formatLocalDatetime(values.startDate),
      endDate: formatLocalDatetime(values.endDate),
    };

    createMutation.mutate({ request: payload, file }, {
      onSuccess: () => {
        notifications.show({
          title: 'Sucesso',
          message: 'Evento criado com sucesso!',
          color: 'green'
        });
        navigate({ to: '/admin/eventos' });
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
    <Paper p="md" radius="md" withBorder bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
      <Title order={3} mb="lg" c="white">Criar Novo Evento</Title>
      
      <form onSubmit={form.onSubmit(handleSubmit)}>
        <TextInput
          label="Título do Evento"
          placeholder="Ex: Encontro de Jovens"
          mb="md"
          withAsterisk
          {...form.getInputProps('title')}
        />
        
        <Textarea
          label="Descrição"
          placeholder="Descreva o evento detalhadamente"
          mb="md"
          withAsterisk
          autosize
          minRows={4}
          {...form.getInputProps('description')}
        />

        <TextInput
          label="Local do Evento"
          placeholder="Ex: Templo Principal"
          mb="md"
          withAsterisk
          {...form.getInputProps('location')}
        />

        <Group grow mb="md">
          <TextInput
            type="datetime-local"
            label="Data de Início"
            withAsterisk
            {...form.getInputProps('startDate')}
          />
          <TextInput
            type="datetime-local"
            label="Data de Término"
            withAsterisk
            {...form.getInputProps('endDate')}
          />
        </Group>
        
        <FileInput
          label="Banner do Evento"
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
          <Button variant="subtle" onClick={() => navigate({ to: '/admin/eventos' })}>
            Cancelar
          </Button>
          <Button type="submit" loading={createMutation.isPending}>
            Salvar
          </Button>
        </Group>
      </form>

      {selectedImageSrc && (
        <EventCropModal
          opened={cropModalOpened}
          imageSrc={selectedImageSrc}
          onClose={() => setCropModalOpened(false)}
          onConfirm={handleCropConfirm}
        />
      )}
    </Paper>
  );
};
