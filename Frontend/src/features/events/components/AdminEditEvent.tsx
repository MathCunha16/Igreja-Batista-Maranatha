import React, { useState } from 'react';
import { TextInput, Textarea, Button, Group, Title, Paper, FileInput, Image, Switch } from '@mantine/core';
import { useForm } from '@mantine/form';
import { useNavigate } from '@tanstack/react-router';
import { notifications } from '@mantine/notifications';
import { useEvent, useUpdateEvent, useUpdateEventStatus } from '../hooks/useEvents';
import { EventCropModal } from './EventCropModal';

export const AdminEditEvent: React.FC<{ eventId: string }> = ({ eventId }) => {
  const navigate = useNavigate();
  const { data: event } = useEvent(eventId);
  const updateMutation = useUpdateEvent();
  const statusMutation = useUpdateEventStatus();
  
  const [file, setFile] = useState<File | null>(null);
  const [previewSrc, setPreviewSrc] = useState<string | null>(event?.bannerUrl || null);
  const [cropModalOpened, setCropModalOpened] = useState(false);
  const [selectedImageSrc, setSelectedImageSrc] = useState<string | null>(null);

  const formatDateForInput = (isoDate: string) => {
    if (!isoDate) return '';
    const date = new Date(isoDate);
    return new Date(date.getTime() - date.getTimezoneOffset() * 60000)
      .toISOString()
      .slice(0, 16);
  };

  const form = useForm({
    initialValues: {
      title: event?.title || '',
      description: event?.description || '',
      location: event?.location || '',
      startDate: formatDateForInput(event?.startDate || ''),
      endDate: formatDateForInput(event?.endDate || ''),
      active: event?.active || false,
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
    const formatLocalDatetime = (val: string) => {
      if (val && val.length === 16) {
        return `${val}:00`;
      }
      return val;
    };

    const payload = {
      title: values.title,
      description: values.description,
      location: values.location,
      startDate: formatLocalDatetime(values.startDate),
      endDate: formatLocalDatetime(values.endDate),
    };

    updateMutation.mutate({ eventId, request: payload, file }, {
      onSuccess: () => {
        if (values.active !== event?.active) {
          if (!(event?.hasRegistrations && !values.active)) {
            statusMutation.mutate({ eventId, active: values.active });
          }
        }
        notifications.show({
          title: 'Sucesso',
          message: 'Evento atualizado com sucesso!',
          color: 'green'
        });
        navigate({ to: '/admin/eventos' });
      },
      onError: (err: Error & { payload?: { message?: string } }) => {
        notifications.show({
          title: 'Erro ao atualizar',
          message: err.payload?.message || 'Verifique os dados e tente novamente',
          color: 'red'
        });
      }
    });
  };

  return (
    <Paper p="md" radius="md" withBorder bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
      <Group justify="space-between" mb="lg">
        <Title order={3} c="white">Editar Evento</Title>
        <Button variant="subtle" onClick={() => navigate({ to: '/admin/eventos/$eventId' as '/', params: { eventId } as Record<string, string> })}>
          Voltar
        </Button>
      </Group>

      <form onSubmit={form.onSubmit(handleSubmit)}>
        <Switch
          label="Evento Ativo"
          description={event?.hasRegistrations ? "Não é possível alterar o status de um evento com inscrições ativas. Utilize a opção de cancelar na listagem." : undefined}
          disabled={event?.hasRegistrations}
          mb="xl"
          {...form.getInputProps('active', { type: 'checkbox' })}
        />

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
          label="Substituir Banner"
          placeholder="Deixe em branco para manter o atual"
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
          <Button type="submit" loading={updateMutation.isPending || statusMutation.isPending}>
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
