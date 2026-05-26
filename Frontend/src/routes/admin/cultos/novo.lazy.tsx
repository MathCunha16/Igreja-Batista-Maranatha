import { createLazyFileRoute, useNavigate } from '@tanstack/react-router';
import { useState } from 'react';
import { Title, Group, Button, Paper, TextInput, Textarea, FileInput, Stack } from '@mantine/core';
import { useForm } from '@mantine/form';
import { IconArrowLeft, IconUpload } from '@tabler/icons-react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { cultosApi } from '@/features/cultos/api/cultosApi';
import { notifications } from '@mantine/notifications';
import type { CreateCultoRequest } from '@/features/cultos/types';
import { SetListInput, type SetListItemLocal } from '@/features/cultos/components/SetListInput';
import { ImageCropperModal } from '@/components/ImageCropperModal';

export const Route = createLazyFileRoute('/admin/cultos/novo')({
  component: AdminCultosNovoPage,
});

function AdminCultosNovoPage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [cropperOpened, setCropperOpened] = useState(false);
  const [imageToCrop, setImageToCrop] = useState<string | null>(null);
  const [originalFileName, setOriginalFileName] = useState('');

  const form = useForm({
    initialValues: {
      title: '',
      date: '',
      description: '',
      preacherName: '',
      youtubeVideoUrl: '',
      documentUrl: '',
      file: null as File | null,
      setList: [] as SetListItemLocal[],
    },
    validate: {
      title: (value) => (value.length < 3 ? 'O título deve ter no mínimo 3 caracteres' : null),
      date: (value) => (!value ? 'A data é obrigatória' : null),
      preacherName: (value) => (!value ? 'O nome do preletor é obrigatório' : null),
      description: (value) => (value.length < 10 ? 'A descrição deve ter no mínimo 10 caracteres' : null),
      youtubeVideoUrl: (value, values) => {
        if (!value && !values.file) {
          return 'Você deve fornecer o link do YouTube ou uma thumbnail personalizada.';
        }
        return null;
      },
      file: (value, values) => {
        if (!value && !values.youtubeVideoUrl) {
          return 'Você deve fornecer uma thumbnail personalizada ou o link do YouTube.';
        }
        return null;
      },
    },
  });

  const createMutation = useMutation({
    mutationFn: (values: typeof form.values) => {
      const { file, ...requestData } = values;
      
      // The API expects 'date' as a datetime string. We ensure it has a time component if it's just a date.
      // Easiest is to append T00:00:00 if they only typed YYYY-MM-DD
      let finalDate = requestData.date;
      if (finalDate && finalDate.length === 10) {
        finalDate = `${finalDate}T20:00:00`; // Default to 8 PM
      }

      const payload: CreateCultoRequest = {
        title: requestData.title,
        date: finalDate,
        description: requestData.description,
        preacherName: requestData.preacherName,
        youtubeVideoUrl: requestData.youtubeVideoUrl || undefined,
        documentUrl: requestData.documentUrl || undefined,
        setList: requestData.setList.map(s => ({ songId: s.songId, position: s.position })),
      };

      return cultosApi.create(payload, file || undefined);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["cultos"] });
      notifications.show({
        title: 'Sucesso',
        message: 'Culto criado com sucesso!',
        color: 'green',
      });
      navigate({ to: '/admin/cultos' });
    },
    onError: (error: Error & { message?: string }) => {
      notifications.show({
        title: 'Erro ao criar culto',
        message: error?.message || 'Verifique os dados e tente novamente.',
        color: 'red',
      });
    }
  });

  const handleFileChange = (file: File | null) => {
    if (file) {
      const reader = new FileReader();
      reader.onload = (e) => {
        setImageToCrop(e.target?.result as string);
        setOriginalFileName(file.name);
        setCropperOpened(true);
      };
      reader.readAsDataURL(file);
    } else {
      form.setFieldValue('file', null);
    }
  };

  const handleCropComplete = (croppedFile: File) => {
    form.setFieldValue('file', croppedFile);
  };

  return (
    <div style={{ maxWidth: 800 }}>
      <Group mb="xl">
        <Button 
          variant="subtle" 
          color="gray" 
          leftSection={<IconArrowLeft size={16} />}
          px={0}
          onClick={() => navigate({ to: '/admin/cultos' })}
        >
          Voltar
        </Button>
        <Title order={2} c="white">Novo Culto</Title>
      </Group>

      <Paper p="xl" radius="md" withBorder bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
        <form onSubmit={form.onSubmit((values) => createMutation.mutate(values))}>
          <Stack gap="md">
            <TextInput
              required
              label="Título do Culto"
              placeholder="Ex: Culto de Celebração"
              {...form.getInputProps('title')}
            />

            <Group grow>
              <TextInput
                required
                type="date"
                label="Data"
                {...form.getInputProps('date')}
              />
              <TextInput
                required
                label="Preletor"
                placeholder="Ex: Pr. João"
                {...form.getInputProps('preacherName')}
              />
            </Group>

            <Textarea
              required
              label="Descrição / Mensagem"
              placeholder="Descreva sobre o que foi a mensagem do culto"
              autosize
              minRows={4}
              {...form.getInputProps('description')}
            />

            <TextInput
              label="Link do Vídeo no YouTube"
              description="Obrigatório se não enviar uma thumbnail personalizada. Se ambos forem fornecidos, o vídeo é vinculado mas a thumbnail personalizada será usada como capa nas listagens."
              placeholder="https://youtube.com/watch?v=..."
              {...form.getInputProps('youtubeVideoUrl')}
            />

            <TextInput
              label="Link do Esboço/Documento (Opcional)"
              placeholder="https://drive.google.com/..."
              {...form.getInputProps('documentUrl')}
            />

            <SetListInput 
              value={form.values.setList} 
              onChange={(newSetList) => form.setFieldValue('setList', newSetList)} 
            />

            <FileInput
              label="Thumbnail Personalizada"
              description="Obrigatória se não informar o link do YouTube. Se ambos forem fornecidos, esta imagem será usada como capa nas listagens."
              placeholder="Clique para selecionar uma imagem"
              leftSection={<IconUpload size={16} />}
              accept="image/png,image/jpeg"
              clearable
              value={form.values.file}
              onChange={handleFileChange}
              error={form.errors.file}
            />

            <Group justify="flex-end" mt="xl">
              <Button 
                type="submit" 
                color="vibe-purple" 
                loading={createMutation.isPending}
              >
                Salvar Culto
              </Button>
            </Group>
          </Stack>
        </form>
      </Paper>

      {imageToCrop && (
        <ImageCropperModal
          opened={cropperOpened}
          onClose={() => setCropperOpened(false)}
          imageSrc={imageToCrop}
          fileName={originalFileName}
          title="Ajustar imagem do culto"
          onCropComplete={handleCropComplete}
        />
      )}
    </div>
  );
}
