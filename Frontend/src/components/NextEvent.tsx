import { Container, Text, Title, Button } from '@mantine/core';
import { IconCalendarEvent, IconArrowRight } from '@tabler/icons-react';
import { useNavigate } from '@tanstack/react-router';
import { useQuery } from '@tanstack/react-query';
import classes from './NextEvent.module.css';
import { eventsApi } from '@/features/events/api/eventsApi';

export function NextEvent() {
  const navigate = useNavigate();

  const { data: eventsData, isLoading } = useQuery({
    queryKey: ['events', 0, 1],
    queryFn: () => eventsApi.getAll(0, 1),
  });

  const event = eventsData?.content?.[0];

  if (isLoading || !event) {
    return null;
  }

  const startDate = new Date(event.startDate);
  
  const formatter = new Intl.DateTimeFormat('pt-BR', {
    day: '2-digit',
    month: 'long',
    hour: '2-digit',
    minute: '2-digit'
  });
  
  const parts = formatter.formatToParts(startDate);
  const day = parts.find(p => p.type === 'day')?.value;
  const month = parts.find(p => p.type === 'month')?.value;
  const hour = parts.find(p => p.type === 'hour')?.value;
  const minute = parts.find(p => p.type === 'minute')?.value;
  
  const formattedDate = `${day} de ${month}, às ${hour}:${minute}`;

  return (
    <section className={classes.wrapper}>
      <Container size="lg">
        <div className={classes.header}>
          <Text className={classes.sectionSubtitle}>Agenda e Atividades</Text>
          <Title className={classes.sectionMainTitle}>Próximo Evento</Title>
        </div>

        <div className={classes.card}>
          <div 
            className={classes.image} 
            style={{ backgroundImage: `url(${event.bannerUrl || ''})` }}
          />
          <div className={classes.overlay} />
          
          <div className={classes.content}>
            <div className={classes.badge}>Próximo Evento</div>
            
            <div className={classes.dateRow}>
              <IconCalendarEvent size={28} stroke={1.5} />
              <Text className={classes.dateText} style={{ textTransform: 'capitalize' }}>
                {formattedDate}
              </Text>
            </div>
            
            <Title className={classes.title}>{event.title}</Title>
            
            <Text className={classes.description} lineClamp={3}>
              {event.description}
            </Text>
            
            <Button
              variant="white"
              color="dark"
              size="lg"
              radius="md"
              rightSection={<IconArrowRight size={20} />}
              onClick={() => navigate({ to: '/eventos' as '/' })}
              style={{ color: 'var(--mantine-color-vibe-purple-9)', fontWeight: 700 }}
            >
              Ver todos os eventos
            </Button>
          </div>
        </div>
      </Container>
    </section>
  );
}
