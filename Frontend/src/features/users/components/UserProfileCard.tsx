import { useCallback, useRef, useState } from 'react';
import {
  Avatar, Box, Button, Divider, FileButton, Group,
  Paper, PasswordInput, Stack, Text, TextInput, Alert,
  Badge, ActionIcon, Tooltip, ThemeIcon,
} from '@mantine/core';
import { useForm } from '@mantine/form';
import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { notifications } from '@mantine/notifications';
import {
  IconUser, IconMail, IconPhone, IconId, IconLock,
  IconCamera, IconAlertTriangle, IconCircleCheck, IconEdit,
  IconDeviceFloppy, IconX, IconShieldCheck, IconCalendarEvent,
} from '@tabler/icons-react';
import { usersApi } from '../api/usersApi';
import { isProfileComplete, roleLabels } from '../types';
import type { UpdateUserRequest } from '../types';
import { AvatarCropModal } from './AvatarCropModal';
import { formatPhone, formatCpf } from '@/utils/masks';
import classes from './UserProfileCard.module.css';

/** Map API error responses to human-readable field messages */
function mapApiError(err: Error & { status?: number; response?: { status?: number; data?: { message?: string; errors?: Array<{ field: string; message: string }> } }; payload?: { message?: string; errors?: Array<{ field: string; message: string }> }; message?: string }): { field?: string; message: string } {
  const status = err?.status ?? err?.response?.status;
  const message: string = err?.payload?.message ?? err?.response?.data?.message ?? err?.message ?? '';

  if (status === 409) {
    if (message.toLowerCase().includes('email') || message.toLowerCase().includes('e-mail')) {
      return { field: 'email', message: 'Este e-mail já está cadastrado em outro perfil.' };
    }
    if (message.toLowerCase().includes('cpf')) {
      return { field: 'cpf', message: 'Este CPF já está associado a outro cadastro.' };
    }
    return { message: 'Conflito de dados: ' + message };
  }
  
  if (status === 400) {
    // Handle validation errors from Spring Boot @Valid
    const errors = err?.payload?.errors ?? err?.response?.data?.errors;
    if (Array.isArray(errors) && errors.length > 0) {
      const firstError = errors[0];
      if (firstError.field === 'cpf') {
         return { field: 'cpf', message: 'CPF inválido. Verifique os números digitados.' };
      }
      if (firstError.field === 'phone') {
         return { field: 'phone', message: 'Telefone inválido.' };
      }
      return { field: firstError.field, message: firstError.message };
    }
    return { message: 'Dados inválidos: ' + (message || 'verifique os campos e tente novamente.') };
  }

  return { message: message || 'Não foi possível salvar as alterações. Tente novamente.' };
}

export function UserProfileCard() {
  const queryClient = useQueryClient();
  const fileInputRef = useRef<() => void>(null);
  const [editMode, setEditMode] = useState(false);
  const [rawImageSrc, setRawImageSrc] = useState<string | null>(null);
  const [cropModalOpen, setCropModalOpen] = useState(false);

  const { data: summary } = useSuspenseQuery({
    queryKey: ['user', 'me'],
    queryFn: () => usersApi.getMe(),
  });

  const { data: user } = useSuspenseQuery({
    queryKey: ['user', 'details', summary.id],
    queryFn: () => usersApi.getDetails(summary.id),
  });

  const profileComplete = isProfileComplete(user);

  const form = useForm<UpdateUserRequest>({
    initialValues: {
      fullName: user.fullName,
      email: user.email ?? '',
      phone: user.phone ? formatPhone(user.phone) : '',
      cpf: user.cpf ? formatCpf(user.cpf) : '',
      password: '',
    },
    validate: {
      fullName: (v) => (!v || v.trim().length < 3 ? 'Mínimo 3 caracteres' : null),
      email: (v) => (!v || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v) ? 'E-mail inválido' : null),
      phone: (v) =>
        v && v.replace(/\D/g, '').length > 0 && !/^\d{11}$/.test(v.replace(/\D/g, ''))
          ? 'Telefone: 11 dígitos com DDD (apenas números)'
          : null,
      cpf: (v) =>
        !user.cpf && v && v.replace(/\D/g, '').length > 0 && !/^\d{11}$/.test(v.replace(/\D/g, ''))
          ? 'CPF deve ter 11 dígitos (apenas números)'
          : null,
    },
  });

  // ── Photo upload ──────────────────────────────────────────────────────────

  const handleFileSelect = useCallback((file: File | null) => {
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      setRawImageSrc(reader.result as string);
      setCropModalOpen(true);
    };
    reader.readAsDataURL(file);
  }, []);

  const photoMutation = useMutation({
    mutationFn: (file: File) => usersApi.uploadPhoto(summary.id, file),
    onSuccess: () => {
      notifications.show({ title: 'Foto atualizada!', message: 'Sua foto de perfil foi alterada.', color: 'green' });
      queryClient.invalidateQueries({ queryKey: ['user', 'details', summary.id] });
      queryClient.invalidateQueries({ queryKey: ['user', 'me'] });
      setCropModalOpen(false);
      setRawImageSrc(null);
      fileInputRef.current?.();
    },
    onError: (err: Error & { response?: { status?: number; data?: { message?: string } } }) => {
      const status = err?.response?.status;
      const msg = status === 413
        ? 'A imagem é muito grande. Máximo permitido: 5 MB.'
        : status === 400
        ? 'Formato inválido. Use JPEG, PNG ou WebP.'
        : err?.response?.data?.message ?? 'Erro ao enviar a foto.';
      notifications.show({ title: 'Erro na foto', message: msg, color: 'red' });
    },
  });

  const handleCropConfirm = useCallback(
    (file: File) => photoMutation.mutate(file),
    [photoMutation]
  );

  // ── Profile update ────────────────────────────────────────────────────────

  const updateMutation = useMutation({
    mutationFn: (values: UpdateUserRequest) => {
      const payload: UpdateUserRequest = {
        fullName: values.fullName,
        email: values.email,
        // Strip formatting — send only digits
        phone: values.phone ? values.phone.replace(/\D/g, '') : undefined,
        cpf: !user.cpf && values.cpf ? values.cpf.replace(/\D/g, '') : undefined,
        password: values.password || undefined,
      };
      return usersApi.updateMe(payload);
    },
    onSuccess: () => {
      notifications.show({ title: 'Perfil atualizado!', message: 'Suas informações foram salvas com sucesso.', color: 'green' });
      queryClient.invalidateQueries({ queryKey: ['user', 'details', summary.id] });
      queryClient.invalidateQueries({ queryKey: ['user', 'me'] });
      setEditMode(false);
    },
    onError: (err: Error & { status?: number; response?: { status?: number; data?: { message?: string; errors?: Array<{ field: string; message: string }> } }; payload?: { message?: string; errors?: Array<{ field: string; message: string }> } }) => {
      const { field, message } = mapApiError(err);
      // If the API tells us which field is conflicting, show inline error
      if (field) {
        form.setFieldError(field, message);
      }
      notifications.show({ title: 'Não foi possível salvar', message, color: 'red' });
    },
  });

  const handleSubmit = useCallback(
    (values: UpdateUserRequest) => updateMutation.mutate(values),
    [updateMutation]
  );

  const handleCancelEdit = useCallback(() => {
    form.setValues({ 
      fullName: user.fullName, 
      email: user.email ?? '', 
      phone: user.phone ? formatPhone(user.phone) : '', 
      cpf: user.cpf ? formatCpf(user.cpf) : '', 
      password: '' 
    });
    form.clearErrors();
    setEditMode(false);
  }, [form, user]);

  // ── Render ────────────────────────────────────────────────────────────────

  return (
    <Stack gap="lg">
      {/* Crop modal */}
      {rawImageSrc && (
        <AvatarCropModal
          opened={cropModalOpen}
          imageSrc={rawImageSrc}
          onClose={() => { setCropModalOpen(false); setRawImageSrc(null); fileInputRef.current?.(); }}
          onConfirm={handleCropConfirm}
          loading={photoMutation.isPending}
        />
      )}

      {/* Incomplete profile banner */}
      {!profileComplete && (
        <Alert
          icon={<IconAlertTriangle size={18} />}
          color="yellow"
          variant="light"
          radius="md"
          title="Complete seu perfil para participar de eventos"
          styles={{ root: { borderLeft: '4px solid var(--mantine-color-yellow-5)' } }}
        >
          <Text size="sm" mb="xs">
            Adicione seu{' '}
            {!user.phone && <Text span fw={700}>telefone</Text>}
            {!user.phone && !user.cpf && ' e '}
            {!user.cpf && <Text span fw={700}>CPF</Text>}
            {' '}para se inscrever em eventos e acessar todos os recursos da comunidade.
          </Text>
          {!editMode && (
            <Button size="xs" color="yellow" onClick={() => setEditMode(true)}>
              Completar agora
            </Button>
          )}
        </Alert>
      )}

      {/* Profile Hero card */}
      <div className={classes.heroCard}>
        {/* Background glow */}
        <div className={classes.heroGlow} />

        <Group gap="xl" align="flex-start" wrap="nowrap" style={{ position: 'relative', zIndex: 1 }}>
          {/* Avatar */}
          <Box style={{ position: 'relative', flexShrink: 0 }}>
            <Avatar
              src={user.profileImageUrl}
              size={110}
              radius="50%"
              color="vibe-purple"
              className={classes.avatar}
            >
              <IconUser size={52} />
            </Avatar>
            <FileButton resetRef={fileInputRef} onChange={handleFileSelect} accept="image/*">
              {(props) => (
                <Tooltip label="Trocar foto de perfil" position="bottom">
                  <ActionIcon
                    {...props}
                    size="lg"
                    radius="xl"
                    color="vibe-purple"
                    variant="filled"
                    className={classes.cameraButton}
                    loading={photoMutation.isPending}
                  >
                    <IconCamera size={16} />
                  </ActionIcon>
                </Tooltip>
              )}
            </FileButton>
          </Box>

          {/* Info */}
          <Stack gap="sm" style={{ flex: 1, minWidth: 0 }}>
            <div>
              <Group gap="xs" align="center" mb={4}>
                <Text className={classes.userName}>{user.fullName}</Text>
                {profileComplete ? (
                  <Tooltip label="Perfil completo">
                    <ThemeIcon size="sm" color="green" variant="transparent">
                      <IconCircleCheck size={18} />
                    </ThemeIcon>
                  </Tooltip>
                ) : (
                  <Tooltip label="Complete seus dados para participar de eventos">
                    <ThemeIcon size="sm" color="yellow" variant="transparent">
                      <IconAlertTriangle size={18} />
                    </ThemeIcon>
                  </Tooltip>
                )}
              </Group>
              <Group gap="xs">
                <Badge
                  color={user.role === 'ADMIN' ? 'vibe-purple' : 'blue'}
                  variant="light"
                  size="sm"
                  leftSection={<IconShieldCheck size={10} />}
                >
                  {roleLabels[user.role] ?? user.role}
                </Badge>
              </Group>
            </div>

            <Group gap="xs" c="dimmed">
              <IconCalendarEvent size={13} />
              <Text size="xs">
                Membro desde{' '}
                {new Date(user.createdAt).toLocaleDateString('pt-BR', { month: 'long', year: 'numeric' })}
              </Text>
            </Group>
          </Stack>

          {!editMode && (
            <Tooltip label="Editar perfil">
              <ActionIcon variant="light" color="vibe-purple" size="lg" onClick={() => setEditMode(true)}>
                <IconEdit size={18} />
              </ActionIcon>
            </Tooltip>
          )}
        </Group>
      </div>

      {/* Edit form */}
      <Paper p="xl" radius="lg" withBorder className={editMode ? classes.formEditing : ''}>
        <form onSubmit={form.onSubmit(handleSubmit)}>
          <Stack gap="md">
            <Group justify="space-between" align="center">
              <Stack gap={2}>
                <Text fw={700} size="md">Informações pessoais</Text>
                {!editMode && (
                  <Text size="xs" c="dimmed">Clique em editar para alterar seus dados</Text>
                )}
              </Stack>
              {editMode ? (
                <Group gap="xs">
                  <Button size="xs" variant="subtle" color="gray" leftSection={<IconX size={13} />} onClick={handleCancelEdit}>
                    Cancelar
                  </Button>
                  <Button size="xs" color="vibe-purple" leftSection={<IconDeviceFloppy size={13} />} type="submit" loading={updateMutation.isPending}>
                    Salvar alterações
                  </Button>
                </Group>
              ) : (
                <Button size="xs" variant="light" color="vibe-purple" leftSection={<IconEdit size={13} />} onClick={() => setEditMode(true)}>
                  Editar
                </Button>
              )}
            </Group>

            <Divider />

            <Group grow gap="md">
              <TextInput
                label="Nome completo"
                leftSection={<IconUser size={16} />}
                disabled={!editMode}
                {...form.getInputProps('fullName')}
              />
              <TextInput
                label="E-mail"
                leftSection={<IconMail size={16} />}
                disabled={!editMode}
                {...form.getInputProps('email')}
              />
            </Group>

            <Group grow gap="md">
              <TextInput
                label="Telefone"
                placeholder={editMode ? '(62) 99999-9999' : '—'}
                description="DDD + número (apenas dígitos)"
                leftSection={<IconPhone size={16} />}
                disabled={!editMode}
                {...form.getInputProps('phone')}
                onChange={(e) => {
                  form.setFieldValue('phone', formatPhone(e.currentTarget.value));
                }}
              />
              <TextInput
                label="CPF"
                placeholder={editMode ? '000.000.000-00' : '—'}
                leftSection={<IconId size={16} />}
                disabled={!editMode || !!user.cpf}
                description={user.cpf ? 'O CPF não pode ser alterado após o cadastro' : 'Apenas números'}
                {...form.getInputProps('cpf')}
                onChange={(e) => {
                  if (!user.cpf) form.setFieldValue('cpf', formatCpf(e.currentTarget.value));
                }}
              />
            </Group>

            {editMode && (
              <>
                <Divider label={<Text size="xs" tt="uppercase" fw={600} style={{ letterSpacing: '0.08em' }}>Segurança</Text>} labelPosition="left" mt="sm" />
                <PasswordInput
                  label="Nova senha"
                  description="Deixe em branco para manter a senha atual"
                  leftSection={<IconLock size={16} />}
                  {...form.getInputProps('password')}
                />
              </>
            )}
          </Stack>
        </form>
      </Paper>
    </Stack>
  );
}
