import React from 'react';
import { Container, Title, Text } from '@mantine/core';
import { useEvents } from '../hooks/useEvents';
import { EventCard } from './EventCard';
import classes from './EventsList.module.css';

export const EventsList: React.FC = () => {
  const { data } = useEvents(0, 50);

  return (
    <section>
      <div className={classes.pageHero}>
        <div className={classes.bgGlowsContainer}>
          <div className={classes.glowBlob1} />
          <div className={classes.glowBlob2} />
          <div className={classes.glowBlob3} />
          <div className={classes.glowBlob4} />
          <div className={classes.glowBlob5} />
        </div>
        <Container size="md" style={{ position: 'relative', zIndex: 1 }}>
          <Title className={classes.title}>
            Próximos <span className={classes.highlight}>Eventos</span>
          </Title>
          <Text className={classes.subtitle}>
            Fique por dentro de tudo o que acontece na nossa comunidade. 
            Participe dos nossos eventos e tenha momentos incríveis de comunhão.
          </Text>
        </Container>
        <div className={classes.heroDivider} />
      </div>

      <Container size="lg" py="xl">
        <div className={classes.grid}>
          {data.content.length > 0 ? (
            data.content.map((event) => (
              <EventCard key={event.id} event={event} />
            ))
          ) : (
            <Text c="dimmed" ta="center" w="100%" mt="xl">
              Nenhum evento programado no momento.
            </Text>
          )}
        </div>
      </Container>
    </section>
  );
};

export default EventsList;
