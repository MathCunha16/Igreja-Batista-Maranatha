import { createLazyFileRoute, Link, useNavigate } from '@tanstack/react-router';
import { useState } from 'react';
import { Title, Group, Button, Paper, TextInput, Textarea, FileInput, Stack, Center, Loader, Text } from '@mantine/core';
import { useForm } from '@mantine/form';
import { IconArrowLeft, IconUpload } from '@tabler/icons-react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { cultosApi } from '@/features/cultos/api/cultosApi';
import { notifications } from '@mantine/notifications';
import type { UpdateCultoRequest } from '@/features/cultos/types';
import { SetListInput, type SetListItemLocal } from '@/features/cultos/components/SetListInput';
import { ImageCropperModal } from '@/components/ImageCropperModal';
import { useEffect } from 'react';

export const Route = createLazyFileRoute('/admin/cultos/$cultoId/editar')({
  component: AdminCultosEditarPage,
});

function AdminCultosEditarPage() {
  const { cultoId } = Route.useParams();
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [cropperOpened, setCropperOpened] = useState(false);
  const [imageToCrop, setImageToCrop] = useState<string | null>(null);
  const [originalFileName, setOriginalFileName] = useState('');

  const { data: culto, isLoading, isError } = useQuery({
    queryKey: ['culto', cultoId],
    queryFn: () => cultosApi.getById(cultoId),
  });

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
        if (!value && !values.file && !culto?.thumbnailUrl) {
          return 'Você deve fornecer o link do YouTube ou uma thumbnail personalizada.';
        }
        return null;
      },
      file: (value, values) => {
        if (!value && !values.youtubeVideoUrl && !culto?.thumbnailUrl) {
          return 'Você deve fornecer uma thumbnail personalizada ou o link do YouTube.';
        }
        return null;
      },
    },
  });

  useEffect(() => {
    if (culto) {
      form.setValues({
        title: culto.title,
        date: culto.date ? culto.date.split('T')[0] : '', // Extract just the date part for input type="date"
        description: culto.description,
        preacherName: culto.preacherName,
        youtubeVideoUrl: culto.youtubeVideoId ? `https://youtube.com/watch?v=${culto.youtubeVideoId}` : '',
        documentUrl: culto.documentUrl || '',
        file: null,
        setList: culto.setList.map(s => ({
          songId: s.songId,
          title: s.title,
          artist: s.artist,
          position: s.position,
        })),
      });
    }
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [culto]);

  const updateMutation = useMutation({
    mutationFn: (values: typeof form.values) => {
      const { file, ...requestData } = values;
      
      let finalDate = requestData.date;
      if (finalDate && finalDate.length === 10) {
        finalDate = `${finalDate}T20:00:00`;
      }

      const originalYoutubeUrl = culto?.youtubeVideoId 
        ? `https://youtube.com/watch?v=${culto.youtubeVideoId}` 
        : '';
      const hasYoutubeUrlChanged = requestData.youtubeVideoUrl !== originalYoutubeUrl;

      const payload: UpdateCultoRequest = {
        title: requestData.title,
        date: finalDate,
        description: requestData.description,
        preacherName: requestData.preacherName,
        youtubeVideoUrl: hasYoutubeUrlChanged ? (requestData.youtubeVideoUrl || undefined) : undefined,
        documentUrl: requestData.documentUrl || undefined,
        setList: requestData.setList.map(s => ({ songId: s.songId, position: s.position })),
      };

      return cultosApi.update(cultoId, payload, file || undefined);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["cultos"] });
      queryClient.invalidateQueries({ queryKey: ["culto", cultoId] });
      notifications.show({
        title: 'Sucesso',
        message: 'Culto atualizado com sucesso!',
        color: 'green',
      });
      navigate({ to: '/admin/cultos' });
    },
    onError: (error: Error & { message?: string }) => {
      notifications.show({
        title: 'Erro ao atualizar culto',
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

  if (isLoading) {
    return <Center py="xl"><Loader color="vibe-purple" /></Center>;
  }

  if (isError || !culto) {
    return <Center py="xl"><Text color="red">Erro ao carregar os dados do culto.</Text></Center>;
  }

  return (
    <div style={{ maxWidth: 800 }}>
      <Group mb="xl">
        <Button 
          component={Link} 
          to="/admin/cultos" 
          variant="subtle" 
          color="gray" 
          leftSection={<IconArrowLeft size={16} />}
          px={0}
        >
          Voltar
        </Button>
        <Title order={2} c="white">Editar Culto</Title>
      </Group>

      <Paper p="xl" radius="md" withBorder bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
        <form onSubmit={form.onSubmit((values) => updateMutation.mutate(values))}>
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
              description="Necessário se o culto não tiver uma thumbnail (ou imagem de capa). Se ambos forem fornecidos, o vídeo é vinculado mas a thumbnail personalizada será usada como capa nas listagens."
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
              label="Nova Thumbnail"
              description="Envie uma imagem apenas se quiser substituir a atual ou se o culto não possuir nem link do YouTube e nem uma thumbnail ativa."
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
                loading={updateMutation.isPending}
              >
                Salvar Alterações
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
          onCropComplete={handleCropComplete}
        />
      )}
    </div>
  );
}
