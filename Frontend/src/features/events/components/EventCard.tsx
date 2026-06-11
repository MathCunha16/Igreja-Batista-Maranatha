import React from 'react';
import { Title, Text, Badge, Group } from '@mantine/core';
import { IconCalendar, IconMapPin, IconArrowRight } from '@tabler/icons-react';
import { Link } from '@tanstack/react-router';
import classes from './EventCard.module.css';
import type { EventViewResponse } from '../types';

interface EventCardProps {
  event: EventViewResponse;
}

export const EventCard: React.FC<EventCardProps> = ({ event }) => {
  const startDate = new Date(event.startDate);
  
  const formattedDate = new Intl.DateTimeFormat('pt-BR', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  }).format(startDate);

  const formattedTime = new Intl.DateTimeFormat('pt-BR', {
    hour: '2-digit',
    minute: '2-digit',
  }).format(startDate);

  return (
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    <Link to={"/eventos/$eventSlug" as any} params={{ eventSlug: event.slug } as any} className={classes.card}>
      <div className={classes.imageSection}>
        <div 
          className={classes.image} 
          style={{ backgroundImage: `url(${event.bannerUrl || '/placeholder-event.jpg'})` }}
        />
        <div className={classes.dateBadge}>
          <Text className={classes.dateDay}>{startDate.getDate()}</Text>
          <Text className={classes.dateMonth}>{startDate.toLocaleString('pt-BR', { month: 'short' }).toUpperCase()}</Text>
        </div>
      </div>

      <div className={classes.content}>
        <Group justify="space-between" mb={4}>
          <Badge color={event.active ? 'vibe-purple' : 'gray'} variant="filled">
            {event.active ? 'ATIVO' : 'ENCERRADO'}
          </Badge>
        </Group>

        <Title className={classes.title} order={3}>
          {event.title}
        </Title>
        
        <Text className={classes.description} lineClamp={2}>
          {event.description}
        </Text>
        
        <div className={classes.metaInfo}>
          <div className={classes.metaItem}>
            <IconCalendar size={16} />
            <Text size="sm">
              {formattedDate} às {formattedTime}
            </Text>
          </div>
          <div className={classes.metaItem}>
            <IconMapPin size={16} />
            <Text size="sm" lineClamp={1}>{event.location}</Text>
          </div>
        </div>
        
        <div className={classes.footer}>
          Ver detalhes <IconArrowRight size={16} stroke={2.5} />
        </div>
      </div>
    </Link>
  );
};
