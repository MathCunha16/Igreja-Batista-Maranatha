import { createLazyFileRoute, useNavigate } from '@tanstack/react-router';
import { useSuspenseQuery } from '@tanstack/react-query';
import React, { Suspense } from 'react';
import {
  Avatar, Badge, Button, Center, Divider, Group,
  Loader, Paper, Stack, Text, Title,
} from '@mantine/core';
import {
  IconArrowLeft, IconUser, IconMail, IconPhone, IconId,
  IconCalendar, IconCircleCheck, IconAlertTriangle,
} from '@tabler/icons-react';
import { usersApi } from '@/features/users/api/usersApi';
import { isProfileComplete, roleLabels } from '@/features/users/types';

export const Route = createLazyFileRoute('/admin/usuarios/$userId/')({
  component: AdminUserDetailPage,
});

const roleColors: Record<string, string> = {
  ADMIN: 'vibe-purple',
  MEMBER: 'blue',
  MINISTRY_LEADER: 'green',
  MINISTRY_MEMBER: 'cyan',
};

const InfoRow = ({ icon, label, value }: { icon: React.ReactNode; label: string; value: string | null }) => (
    <Group gap="md">
      <Text c="dimmed" style={{ minWidth: 20 }}>{icon}</Text>
      <Stack gap={0}>
        <Text size="xs" c="dimmed" tt="uppercase" fw={600} style={{ letterSpacing: '0.05em' }}>{label}</Text>
        <Text size="sm" fw={500}>{value || <Text span c="dimmed" fs="italic">Não informado</Text>}</Text>
      </Stack>
    </Group>
  );

function UserDetailContent({ userId }: { userId: string }) {
  const { data: user } = useSuspenseQuery({
    queryKey: ['user', 'details', userId],
    queryFn: () => usersApi.getDetails(userId),
  });

  const profileComplete = isProfileComplete(user);

  return (
    <Stack gap="lg">
      <Paper
        p="xl"
        radius="lg"
        withBorder
        style={{
          background: 'linear-gradient(135deg, rgba(172,88,233,0.06) 0%, transparent 60%)',
          borderColor: 'rgba(172,88,233,0.2)',
        }}
      >
        <Group gap="xl" align="flex-start" wrap="nowrap">
          <Avatar
            src={user.profileImageUrl}
            size={100}
            radius="xl"
            color="vibe-purple"
            style={{ border: '3px solid rgba(172,88,233,0.4)', flexShrink: 0 }}
          >
            <IconUser size={48} />
          </Avatar>

          <Stack gap={4} style={{ flex: 1, minWidth: 0 }}>
            <Group gap="sm">
              <Text fw={800} size="xl" style={{ fontFamily: 'Plus Jakarta Sans, sans-serif' }}>
                {user.fullName}
              </Text>
              {profileComplete
                ? <IconCircleCheck size={20} color="var(--mantine-color-green-5)" />
                : <IconAlertTriangle size={20} color="var(--mantine-color-yellow-5)" />
              }
            </Group>

            <Group gap="xs">
              <Badge color={roleColors[user.role] ?? 'gray'} variant="light" size="sm">
                {roleLabels[user.role] ?? user.role}
              </Badge>
              <Badge color={profileComplete ? 'green' : 'yellow'} variant="dot" size="sm">
                {profileComplete ? 'Perfil completo' : 'Perfil incompleto'}
              </Badge>
            </Group>

            <Group gap="xs" mt={4}>
              <IconCalendar size={13} color="var(--mantine-color-dimmed)" />
              <Text size="xs" c="dimmed">
                Cadastrado em{' '}
                {new Date(user.createdAt).toLocaleDateString('pt-BR', {
                  day: '2-digit', month: 'long', year: 'numeric',
                })}
              </Text>
            </Group>
          </Stack>
        </Group>
      </Paper>

      <Paper p="xl" radius="lg" withBorder>
        <Stack gap="md">
          <Text fw={700} size="lg">Dados cadastrais</Text>
          <Divider />

          <InfoRow icon={<IconMail size={16} />} label="E-mail" value={user.email} />
          <InfoRow icon={<IconPhone size={16} />} label="Telefone" value={user.phone} />
          <InfoRow icon={<IconId size={16} />} label="CPF" value={user.cpf} />
        </Stack>
      </Paper>
    </Stack>
  );
}

function AdminUserDetailPage() {
  const { userId } = Route.useParams();
  const navigate = useNavigate();

  return (
    <>
      <Group mb="xl">
        <Button
          variant="subtle"
          color="gray"
          leftSection={<IconArrowLeft size={16} />}
          size="sm"
          onClick={() => navigate({ to: '/admin/usuarios' })}
        >
          Voltar para usuários
        </Button>
      </Group>

      <Group gap="sm" mb="xl">
        <IconUser size={28} color="var(--mantine-color-vibe-purple-4)" />
        <Title order={2} c="white">Detalhe do Usuário</Title>
      </Group>

      <Suspense fallback={<Center py="xl"><Loader color="vibe-purple" /></Center>}>
        <UserDetailContent userId={userId} />
      </Suspense>
    </>
  );
}
