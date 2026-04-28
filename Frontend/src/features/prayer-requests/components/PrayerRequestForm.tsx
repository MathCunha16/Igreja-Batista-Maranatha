import { useCallback } from 'react';
import {
  Paper, TextInput, Textarea, Checkbox, Stack, Button,
  Group, Text, Switch, Collapse, Alert,
} from '@mantine/core';
import { useForm } from '@mantine/form';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { IconHeartHandshake, IconLock, IconEye, IconInfoCircle, IconUser } from '@tabler/icons-react';
import { notifications } from '@mantine/notifications';
import { prayerRequestsApi } from '../api/prayerRequestsApi';
import { prayerRequestKeys } from '../hooks/usePrayerRequests';
import type { CreatePrayerRequestDTO } from '../types';

interface PrayerRequestFormProps {
  isLoggedIn: boolean;
}

interface FormValues {
  text: string;
  isAnonymous: boolean;
  isPrivate: boolean;
  guestName: string;
}

export function PrayerRequestForm({ isLoggedIn }: PrayerRequestFormProps) {
  const queryClient = useQueryClient();

  const form = useForm<FormValues>({
    initialValues: {
      text: '',
      isAnonymous: false,
      isPrivate: false,
      guestName: '',
    },
    validate: {
      text: (v) => (v.trim().length < 10 ? 'O pedido deve ter no mínimo 10 caracteres' : null),
      guestName: (v, values) => {
        if (!isLoggedIn && !values.isAnonymous && v.trim().length === 0) {
          return 'Informe seu nome ou marque como anônimo';
        }
        return null;
      },
    },
  });

  const createMutation = useMutation({
    mutationFn: (values: FormValues) => {
      const dto: CreatePrayerRequestDTO = {
        text: values.text,
        isAnonymous: values.isAnonymous,
        isPrivate: values.isPrivate,
        guestName: !isLoggedIn && !values.isAnonymous ? values.guestName : undefined,
      };
      return prayerRequestsApi.create(dto);
    },
    onSuccess: () => {
      notifications.show({
        title: 'Pedido enviado 🙏',
        message: 'Seu pedido de oração foi recebido. Estaremos orando por você!',
        color: 'green',
      });
      form.reset();
      queryClient.invalidateQueries({ queryKey: ['prayer-requests'] });
    },
    onError: () => {
      notifications.show({
        title: 'Erro ao enviar',
        message: 'Não foi possível enviar seu pedido. Tente novamente.',
        color: 'red',
      });
    },
  });

  const handleSubmit = useCallback(
    (values: FormValues) => createMutation.mutate(values),
    [createMutation]
  );

  return (
    <Paper
      p="xl"
      radius="lg"
      withBorder
      style={{
        borderColor: 'var(--mantine-color-vibe-purple-9)',
        background: 'linear-gradient(135deg, rgba(172,88,233,0.05) 0%, transparent 60%)',
      }}
    >
      <Group mb="lg" gap="sm">
        <IconHeartHandshake size={28} color="var(--mantine-color-vibe-purple-4)" />
        <div>
          <Text fw={700} size="xl" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
            Faça um Pedido de Oração
          </Text>
          <Text size="sm" c="dimmed">
            Nossa equipe irá orar por você. Pode compartilhar com confiança.
          </Text>
        </div>
      </Group>

      <form onSubmit={form.onSubmit(handleSubmit)}>
        <Stack gap="md">
          {/* Guest name — only for unauthenticated users */}
          {!isLoggedIn && (
            <Collapse in={!form.values.isAnonymous}>
              <TextInput
                label="Seu nome"
                placeholder="Como podemos te chamar?"
                leftSection={<IconUser size={16} />}
                {...form.getInputProps('guestName')}
              />
            </Collapse>
          )}

          <Textarea
            label="Seu pedido de oração"
            placeholder="Compartilhe o que está no seu coração. Mínimo 10 caracteres."
            minRows={4}
            maxRows={10}
            autosize
            maxLength={800}
            description={`${form.values.text.length}/800 caracteres`}
            {...form.getInputProps('text')}
          />

          <Stack gap="xs">
            <Checkbox
              label={
                <Group gap={6}>
                  <Text size="sm" fw={500}>Enviar como anônimo</Text>
                  <Text size="xs" c="dimmed">— ninguém verá seu nome, mesmo se você estiver logado</Text>
                </Group>
              }
              color="vibe-purple"
              {...form.getInputProps('isAnonymous', { type: 'checkbox' })}
            />

            <Switch
              label={
                <Group gap={6}>
                  <IconLock size={14} />
                  <Text size="sm" fw={500}>Pedido privado</Text>
                </Group>
              }
              description="Se ativado, somente os pastores e administradores poderão ler este pedido"
              color="vibe-purple"
              {...form.getInputProps('isPrivate', { type: 'checkbox' })}
            />
          </Stack>

          {form.values.isPrivate && (
            <Alert
              icon={<IconLock size={16} />}
              color="vibe-purple"
              variant="light"
              radius="md"
            >
              Este pedido será <strong>confidencial</strong>. Apenas administradores e pastores terão acesso.
            </Alert>
          )}

          {!form.values.isPrivate && (
            <Alert
              icon={<IconEye size={16} />}
              color="blue"
              variant="light"
              radius="md"
            >
              Este pedido aparecerá no feed de orações, visível para membros logados da comunidade.
            </Alert>
          )}

          {!isLoggedIn && (
            <Alert
              icon={<IconInfoCircle size={16} />}
              color="gray"
              variant="light"
              radius="md"
            >
              Você está enviando como visitante. <strong>Entre na sua conta</strong> para acompanhar seus pedidos depois.
            </Alert>
          )}

          <Group justify="flex-end">
            <Button
              type="submit"
              size="md"
              color="vibe-purple"
              leftSection={<IconHeartHandshake size={18} />}
              loading={createMutation.isPending}
              radius="md"
            >
              Enviar Pedido de Oração
            </Button>
          </Group>
        </Stack>
      </form>
    </Paper>
  );
}
