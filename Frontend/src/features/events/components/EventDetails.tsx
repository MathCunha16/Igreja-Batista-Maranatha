import React, { Suspense } from 'react';
import { Container, Title, Text, ActionIcon, Group, Badge, Skeleton, ThemeIcon, Button, Paper } from '@mantine/core';
import { useEventBySlug } from '../hooks/useEvents';
import { IconArrowLeft, IconCalendar, IconMapPin, IconPhoto, IconChevronRight } from '@tabler/icons-react';
import { Link } from '@tanstack/react-router';
import classes from './EventDetails.module.css';
import { PublicEventTickets } from './PublicEventTickets';

interface EventDetailsProps {
  eventSlug: string;
}

export const EventDetails: React.FC<EventDetailsProps> = ({ eventSlug }) => {
  const { data: event } = useEventBySlug(eventSlug);

  const startDate = new Date(event.startDate);
  const endDate = new Date(event.endDate);
  
  const formattedStartDate = new Intl.DateTimeFormat('pt-BR', {
    day: '2-digit',
    month: 'long',
    year: 'numeric',
  }).format(startDate);

  const formattedStartTime = new Intl.DateTimeFormat('pt-BR', {
    hour: '2-digit',
    minute: '2-digit',
  }).format(startDate);

  const formattedEndDate = new Intl.DateTimeFormat('pt-BR', {
    day: '2-digit',
    month: 'long',
    year: 'numeric',
  }).format(endDate);

  const formattedEndTime = new Intl.DateTimeFormat('pt-BR', {
    hour: '2-digit',
    minute: '2-digit',
  }).format(endDate);

  return (
    <div className={classes.wrapper}>
      <div className={classes.hero}>
        <div 
          className={classes.heroImage} 
          style={{ backgroundImage: `url(${event.bannerUrl || '/placeholder-event.jpg'})` }}
        />
        <div className={classes.overlay} />
        <Container size="lg" className={classes.content} style={{ width: '100%' }}>
          <Group mb="xl">
            <ActionIcon
              component={Link}
              to="/eventos"
              variant="white"
              color="dark"
              size="lg"
              radius="xl"
            >
              <IconArrowLeft size={20} />
            </ActionIcon>
          </Group>
          <Group mb="sm">
            <Text className={classes.label}>EVENTO</Text>
            <Badge color={event.active ? 'vibe-purple' : 'gray'} variant="filled">
              {event.active ? 'ATIVO' : 'ENCERRADO'}
            </Badge>
          </Group>
          <Title className={classes.title}>{event.title}</Title>
          
          <Group mt="xl" gap="xl" className={classes.metaGroup}>
            <div className={classes.metaItem}>
              <IconCalendar size={24} className={classes.metaIcon} />
              <div>
                <Text size="sm" c="dimmed">Início</Text>
                <Text fw={600} size="lg" c="white" mb={4}>
                  {formattedStartDate} às {formattedStartTime}
                </Text>
                <Text size="sm" c="dimmed">Fim</Text>
                <Text fw={600} size="lg" c="white">
                  {formattedEndDate} às {formattedEndTime}
                </Text>
              </div>
            </div>
            <div className={classes.metaItem}>
              <IconMapPin size={24} className={classes.metaIcon} />
              <div>
                <Text size="sm" c="dimmed">Local</Text>
                <Text fw={600} size="lg" c="white">{event.location}</Text>
              </div>
            </div>
          </Group>
        </Container>
      </div>

      <Container size="lg">
        <div className={classes.descriptionWrapper}>
          <Text className={classes.description}>
            {event.description}
          </Text>

          {event.linkedAlbumId && (
            <Paper 
              withBorder 
              radius="lg" 
              p={{ base: "md", sm: "xl" }} 
              mt="xl"
              style={{
                background: 'linear-gradient(135deg, rgba(26, 26, 26, 0.7) 0%, rgba(38, 22, 54, 0.5) 100%)',
                borderColor: 'rgba(168, 85, 247, 0.3)',
                position: 'relative',
                overflow: 'hidden'
              }}
            >
              <div 
                style={{
                  position: 'absolute',
                  top: -50,
                  right: -50,
                  width: 150,
                  height: 150,
                  background: 'var(--mantine-color-vibe-purple-9)',
                  filter: 'blur(80px)',
                  opacity: 0.4,
                  pointerEvents: 'none'
                }}
              />
              <div
                style={{
                  display: 'flex',
                  flexDirection: 'row',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  gap: 'var(--mantine-spacing-xl)',
                  flexWrap: 'wrap'
                }}
              >
                <div style={{ display: 'flex', gap: 'var(--mantine-spacing-md)', alignItems: 'center', flexWrap: 'wrap', flex: 1 }}>
                  <ThemeIcon size={48} radius="md" color="vibe-purple" variant="gradient" gradient={{ from: 'vibe-purple.6', to: 'vibe-purple.9', deg: 135 }}>
                    <IconPhoto size={24} />
                  </ThemeIcon>
                  <div style={{ minWidth: 260, flex: 1 }}>
                    <Text fw={700} size="lg" c="white" mb={2}>Galeria de Fotos</Text>
                    <Text size="sm" c="gray.4" style={{ maxWidth: 550 }}>
                      Os momentos marcantes deste evento foram registrados. Veja todas as fotos em nossa galeria oficial.
                    </Text>
                  </div>
                </div>
                <Button
                  component={Link}
                  to={`/galeria/${event.linkedAlbumId}`}
                  variant="filled"
                  color="vibe-purple"
                  radius="md"
                  rightSection={<IconChevronRight size={16} />}
                  style={{ flexShrink: 0 }}
                  w={{ base: '100%', xs: 'auto' }}
                >
                  Ver Álbum Completo
                </Button>
              </div>
            </Paper>
          )}

          {event.active && (
            <Suspense fallback={<Skeleton height={100} mt="xl" radius="md" />}>
              <PublicEventTickets eventId={event.id} eventSlug={event.slug} />
            </Suspense>
          )}
        </div>
      </Container>
    </div>
  );
};

export default EventDetails;
