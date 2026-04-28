import { useCallback, useEffect, useRef, useState } from 'react';
import {
  Modal, TextInput, Textarea, Switch, Stack, Button, Group,
  Text, ActionIcon, Box, FileButton, Slider, Tooltip,
} from '@mantine/core';
import { useForm } from '@mantine/form';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { notifications } from '@mantine/notifications';
import { IconUpload, IconX, IconPin, IconCrop, IconCheck } from '@tabler/icons-react';
import Cropper from 'react-easy-crop';
import type { Area } from 'react-easy-crop';
import { getCroppedImg } from '@/utils/cropImage';
import { noticesApi } from '../api/noticesApi';
import type { NoticeViewResponse } from '../types';

interface NoticeFormModalProps {
  opened: boolean;
  onClose: () => void;
  notice?: NoticeViewResponse | null;
}

interface FormValues {
  title: string;
  content: string;
  isHighlighted: boolean;
}

type Step = 'form' | 'crop';

export function NoticeFormModal({ opened, onClose, notice }: NoticeFormModalProps) {
  const queryClient = useQueryClient();
  const resetFileRef = useRef<() => void>(null);
  const isEditMode = !!notice;

  // ── Image state ────────────────────────────────────────────────────
  const [rawImageSrc, setRawImageSrc] = useState<string | null>(null);
  const [croppedFile, setCroppedFile] = useState<File | null>(null);
  const [croppedPreview, setCroppedPreview] = useState<string | null>(null);
  const [step, setStep] = useState<Step>('form');

  // Crop state
  const [crop, setCrop] = useState({ x: 0, y: 0 });
  const [zoom, setZoom] = useState(1);
  const [croppedAreaPixels, setCroppedAreaPixels] = useState<Area | null>(null);

  // ── Form ───────────────────────────────────────────────────────────
  const form = useForm<FormValues>({
    initialValues: { title: '', content: '', isHighlighted: false },
    validate: {
      title: (v) => (v.trim().length < 3 ? 'Mínimo 3 caracteres' : null),
      content: (v) => (v.trim().length < 5 ? 'Mínimo 5 caracteres' : null),
    },
  });

  // Populate on edit
  useEffect(() => {
    if (opened) {
      if (notice) {
        form.setValues({ title: notice.title, content: notice.content, isHighlighted: notice.highlighted });
        setCroppedPreview(notice.imageUrl ?? null);
      } else {
        form.reset();
        setCroppedPreview(null);
      }
      setRawImageSrc(null);
      setCroppedFile(null);
      setStep('form');
      setZoom(1);
      setCrop({ x: 0, y: 0 });
    }
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [opened, notice]);

  // ── Image handlers ─────────────────────────────────────────────────
  const handleFileSelect = useCallback((file: File | null) => {
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      setRawImageSrc(reader.result as string);
      setStep('crop');
    };
    reader.readAsDataURL(file);
  }, []);

  const onCropComplete = useCallback((_: Area, areaPixels: Area) => {
    setCroppedAreaPixels(areaPixels);
  }, []);

  const handleCropConfirm = useCallback(async () => {
    if (!rawImageSrc || !croppedAreaPixels) return;
    const file = await getCroppedImg(rawImageSrc, croppedAreaPixels, 'notice-image.jpg');
    setCroppedFile(file);
    setCroppedPreview(URL.createObjectURL(file));
    setStep('form');
  }, [rawImageSrc, croppedAreaPixels]);

  const handleRemoveImage = useCallback(() => {
    setCroppedFile(null);
    setCroppedPreview(null);
    setRawImageSrc(null);
    resetFileRef.current?.();
  }, []);

  const handleCropCancel = useCallback(() => {
    setRawImageSrc(null);
    setStep('form');
    resetFileRef.current?.();
  }, []);

  // ── Mutation ────────────────────────────────────────────────────────
  const mutation = useMutation({
    mutationFn: (values: FormValues) => {
      const file = croppedFile ?? undefined;
      if (isEditMode) {
        return noticesApi.update(
          notice.id,
          { title: values.title, content: values.content, isHighlighted: values.isHighlighted },
          file
        );
      }
      return noticesApi.create(
        { title: values.title, content: values.content, isHighlighted: values.isHighlighted },
        file
      );
    },
    onSuccess: () => {
      notifications.show({
        title: isEditMode ? 'Aviso atualizado!' : 'Aviso publicado!',
        message: isEditMode ? 'Alterações salvas.' : 'O aviso já está visível para os fiéis.',
        color: 'green',
      });
      queryClient.invalidateQueries({ queryKey: ['notices'] });
      onClose();
    },
    onError: () => {
      notifications.show({ title: 'Erro', message: 'Não foi possível salvar. Tente novamente.', color: 'red' });
    },
  });

  const handleSubmit = useCallback(
    (values: FormValues) => mutation.mutate(values),
    [mutation]
  );

  // ── Render ──────────────────────────────────────────────────────────
  return (
    <Modal
      opened={opened}
      onClose={step === 'crop' ? handleCropCancel : onClose}
      title={
        <Group gap="xs">
          {step === 'crop' ? (
            <IconCrop size={18} color="var(--mantine-color-vibe-purple-4)" />
          ) : (
            <IconPin size={18} color="var(--mantine-color-vibe-purple-4)" />
          )}
          <Text fw={700} size="lg">
            {step === 'crop' ? 'Ajustar imagem' : isEditMode ? 'Editar Aviso' : 'Novo Aviso'}
          </Text>
        </Group>
      }
      size={step === 'crop' ? 'xl' : 'lg'}
      centered
      overlayProps={{ backgroundOpacity: 0.6, blur: 4 }}
    >
      {step === 'crop' && rawImageSrc ? (
        // ── Crop screen ───────────────────────────────────────────────
        <Stack gap="md">
          <Box
            style={{
              position: 'relative',
              width: '100%',
              height: 420,
              borderRadius: 12,
              overflow: 'hidden',
              background: '#0a0a0a',
            }}
          >
            <Cropper
              image={rawImageSrc}
              crop={crop}
              zoom={zoom}
              aspect={16 / 9}
              onCropChange={setCrop}
              onZoomChange={setZoom}
              onCropComplete={onCropComplete}
            />
          </Box>

          <Stack gap="xs">
            <Text size="xs" c="dimmed">Zoom</Text>
            <Slider
              value={zoom}
              min={1}
              max={3}
              step={0.01}
              onChange={setZoom}
              color="vibe-purple"
              size="sm"
              label={null}
            />
          </Stack>

          <Group justify="flex-end">
            <Button variant="subtle" color="gray" onClick={handleCropCancel}>
              Cancelar
            </Button>
            <Button
              color="vibe-purple"
              leftSection={<IconCheck size={16} />}
              onClick={handleCropConfirm}
            >
              Confirmar recorte
            </Button>
          </Group>
        </Stack>
      ) : (
        // ── Form screen ───────────────────────────────────────────────
        <form onSubmit={form.onSubmit(handleSubmit)}>
          <Stack gap="md">
            <TextInput
              label="Título"
              placeholder="Ex: Reunião de Oração — Quarta-feira"
              required
              {...form.getInputProps('title')}
            />

            <Textarea
              label="Conteúdo"
              placeholder="Descreva o aviso..."
              minRows={4}
              autosize
              required
              {...form.getInputProps('content')}
            />

            <Switch
              label="Destacar este aviso"
              description="Avisos em destaque aparecem em primeiro, com tratamento visual especial"
              color="vibe-purple"
              {...form.getInputProps('isHighlighted', { type: 'checkbox' })}
            />

            {/* Image section */}
            <Box>
              <Text size="sm" fw={500} mb={8}>
                Imagem{' '}
                <Text span c="dimmed" size="xs">(opcional · proporção 16:9)</Text>
              </Text>

              {croppedPreview ? (
                <Box style={{ position: 'relative', borderRadius: 12, overflow: 'hidden', border: '1px solid rgba(255,255,255,0.08)' }}>
                  <img
                    src={croppedPreview}
                    alt="Preview"
                    style={{ width: '100%', aspectRatio: '16/9', objectFit: 'cover', display: 'block' }}
                  />
                  <Box style={{ position: 'absolute', top: 8, right: 8, display: 'flex', gap: 6 }}>
                    <Tooltip label="Alterar imagem">
                      <FileButton
                        resetRef={resetFileRef}
                        onChange={handleFileSelect}
                        accept="image/*"
                      >
                        {(props) => (
                          <ActionIcon {...props} size="sm" color="white" variant="filled" radius="xl" style={{ background: 'rgba(0,0,0,0.6)' }}>
                            <IconCrop size={12} />
                          </ActionIcon>
                        )}
                      </FileButton>
                    </Tooltip>
                    <Tooltip label="Remover imagem">
                      <ActionIcon size="sm" color="red" variant="filled" radius="xl" onClick={handleRemoveImage}>
                        <IconX size={12} />
                      </ActionIcon>
                    </Tooltip>
                  </Box>
                </Box>
              ) : (
                <FileButton
                  resetRef={resetFileRef}
                  onChange={handleFileSelect}
                  accept="image/*"
                >
                  {(props) => (
                    <Box
                      {...props}
                      component="button"
                      type="button"
                      style={{
                        width: '100%',
                        height: 100,
                        border: '2px dashed rgba(172,88,233,0.3)',
                        borderRadius: 12,
                        background: 'rgba(172,88,233,0.04)',
                        display: 'flex',
                        flexDirection: 'column',
                        alignItems: 'center',
                        justifyContent: 'center',
                        gap: 8,
                        cursor: 'pointer',
                        transition: 'border-color 0.2s, background 0.2s',
                      }}
                      onMouseEnter={(e) => {
                        (e.currentTarget as HTMLElement).style.borderColor = 'rgba(172,88,233,0.7)';
                        (e.currentTarget as HTMLElement).style.background = 'rgba(172,88,233,0.08)';
                      }}
                      onMouseLeave={(e) => {
                        (e.currentTarget as HTMLElement).style.borderColor = 'rgba(172,88,233,0.3)';
                        (e.currentTarget as HTMLElement).style.background = 'rgba(172,88,233,0.04)';
                      }}
                    >
                      <IconUpload size={22} color="var(--mantine-color-vibe-purple-4)" />
                      <Text size="sm" c="dimmed">
                        Clique para adicionar uma imagem
                      </Text>
                    </Box>
                  )}
                </FileButton>
              )}
            </Box>

            <Group justify="flex-end" mt="sm">
              <Button variant="subtle" color="gray" onClick={onClose}>
                Cancelar
              </Button>
              <Button type="submit" color="vibe-purple" loading={mutation.isPending}>
                {isEditMode ? 'Salvar alterações' : 'Publicar aviso'}
              </Button>
            </Group>
          </Stack>
        </form>
      )}
    </Modal>
  );
}
