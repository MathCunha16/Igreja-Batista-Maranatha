import React from 'react';
import { Container, Title, Text } from '@mantine/core';
import { useMinistries } from '../hooks/useMinistries';
import { MinistryCard } from './MinistryCard';
import classes from './MinistriesList.module.css';

export const MinistriesList: React.FC = () => {
  const { data } = useMinistries(0, 50);

  return (
    <section>
      {/* Cinematic header – same pattern as /avisos */}
      <div className={classes.pageHero}>
        <div className={classes.heroGlow} />
        <Container size="md" style={{ position: 'relative', zIndex: 1 }}>
          <Title className={classes.title}>
            Nossos <span className={classes.highlight}>Ministérios</span>
          </Title>
          <Text className={classes.subtitle}>
            Descubra onde você pode servir e crescer. Nossos ministérios são o
            coração da nossa comunidade, onde vidas são transformadas e talentos
            são dedicados ao Reino.
          </Text>
        </Container>
        <div className={classes.heroDivider} />
      </div>

      {/* Cards grid */}
      <Container size="lg" py="xl">
        <div className={classes.grid}>
          {data.content.map((ministry) => (
            <MinistryCard key={ministry.id} ministry={ministry} />
          ))}
        </div>
      </Container>
    </section>
  );
};

export default MinistriesList;
