import React from 'react';
import { Title, Paper, Group, Button, Badge, Text, Grid, Image, Tabs } from '@mantine/core';
import { useNavigate } from '@tanstack/react-router';
import { IconCalendar, IconMapPin, IconEdit, IconArrowLeft, IconTicket, IconUsers } from '@tabler/icons-react';
import { useEvent } from '../hooks/useEvents';
import { AdminEventTickets } from './AdminEventTickets';
import { AdminEventRegistrations } from '@/features/registrations/components/AdminEventRegistrations';

export const AdminViewEvent: React.FC<{ eventId: string }> = ({ eventId }) => {
  const navigate = useNavigate();
  const { data: event } = useEvent(eventId);

  const formatDate = (isoDate: string) => {
    return new Date(isoDate).toLocaleString('pt-BR', {
      dateStyle: 'short',
      timeStyle: 'short'
    });
  };

  return (
    <>
      <Group justify="space-between" mb="lg">
        <Group>
          <Button
            variant="subtle"
            leftSection={<IconArrowLeft size={16} />}
            onClick={() => navigate({ to: '/admin/eventos' })}
          >
            Voltar
          </Button>
          <Title order={2} c="white">Detalhes do Evento</Title>
        </Group>
        <Button
          leftSection={<IconEdit size={16} />}
          onClick={() => navigate({ to: "/admin/eventos/$eventId/editar" as "/", params: { eventId } as Record<string, string> })}
        >
          Editar Evento
        </Button>
      </Group>

      <Grid gutter="lg" mb="lg">
        <Grid.Col span={{ base: 12, md: 8 }}>
          <Paper p="xl" radius="md" withBorder bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
            <Group justify="space-between" align="flex-start" mb="lg">
              <div>
                <Title order={3} c="white" mb="xs">{event.title}</Title>
                <Badge color={event.active ? 'blue' : 'gray'} mb="md">
                  {event.active ? 'Ativo' : 'Encerrado'}
                </Badge>
              </div>
            </Group>

            <Group gap="xl" mb="xl">
              <Group gap="xs">
                <IconCalendar size={20} style={{ color: 'var(--mantine-color-vibe-purple-4)' }} />
                <div>
                  <Text size="xs" c="dimmed">Data e Hora</Text>
                  <Text size="sm" fw={500} c="white">
                    {formatDate(event.startDate)} até {formatDate(event.endDate)}
                  </Text>
                </div>
              </Group>

              <Group gap="xs">
                <IconMapPin size={20} style={{ color: 'var(--mantine-color-vibe-purple-4)' }} />
                <div>
                  <Text size="xs" c="dimmed">Local</Text>
                  <Text size="sm" fw={500} c="white">{event.location}</Text>
                </div>
              </Group>
            </Group>

            <Text size="sm" c="dimmed" mb="xs">Descrição</Text>
            <Text style={{ whiteSpace: 'pre-wrap' }} c="white">
              {event.description}
            </Text>
          </Paper>
        </Grid.Col>

        <Grid.Col span={{ base: 12, md: 4 }}>
          <Paper p="md" radius="md" withBorder bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
            <Text fw={500} c="white" mb="md">Banner do Evento</Text>
            {event.bannerUrl ? (
              <Image
                src={event.bannerUrl}
                radius="md"
                fallbackSrc="https://placehold.co/600x400?text=Sem+Imagem"
              />
            ) : (
              <div style={{ padding: '2rem', textAlign: 'center', backgroundColor: 'var(--mantine-color-dark-6)', borderRadius: '8px' }}>
                <Text c="dimmed">Nenhum banner cadastrado</Text>
              </div>
            )}
          </Paper>
        </Grid.Col>
      </Grid>

      <Paper p="xl" radius="md" withBorder bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
        <Tabs defaultValue="tickets">
          <Tabs.List mb="lg">
            <Tabs.Tab value="tickets" leftSection={<IconTicket size={16} />}>
              Ingressos e Lotes
            </Tabs.Tab>
            <Tabs.Tab value="registrations" leftSection={<IconUsers size={16} />}>
              Inscrições
            </Tabs.Tab>
          </Tabs.List>

          <Tabs.Panel value="tickets">
            <AdminEventTickets eventId={eventId} />
          </Tabs.Panel>

          <Tabs.Panel value="registrations">
            <AdminEventRegistrations eventId={eventId} />
          </Tabs.Panel>
        </Tabs>
      </Paper>
    </>
  );
};
