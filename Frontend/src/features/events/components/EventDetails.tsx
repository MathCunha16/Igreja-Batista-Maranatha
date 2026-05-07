import React, { Suspense } from 'react';
import { Container, Title, Text, ActionIcon, Group, Badge, Skeleton } from '@mantine/core';
import { useEventBySlug } from '../hooks/useEvents';
import { IconArrowLeft, IconCalendar, IconMapPin } from '@tabler/icons-react';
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

          {event.active && (
            <Suspense fallback={<Skeleton height={100} mt="xl" radius="md" />}>
              <PublicEventTickets eventId={event.id} />
            </Suspense>
          )}
        </div>
      </Container>
    </div>
  );
};

export default EventDetails;
