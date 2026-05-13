import { useState } from 'react';
import { Container, Grid, Text, Title, Button } from '@mantine/core';
import { useIntersection } from '@mantine/hooks';
import { useNavigate } from '@tanstack/react-router';
import cx from 'clsx';
import classes from './WelcomeGrid.module.css';
import fotoOracao from '../assets/pastor_grid.webp';

export function WelcomeGrid() {
  const navigate = useNavigate();
  const { ref, entry } = useIntersection({
    rootMargin: '-150px 0px',
  });

  const [hasAnimated, setHasAnimated] = useState(false);

  if (entry?.isIntersecting && !hasAnimated) {
    setHasAnimated(true);
  }

  return (
    <section className={classes.wrapper} ref={ref}>
      <Container size="lg">
        <Grid gutter={50} align="center">
          
          <Grid.Col span={{ base: 12, md: 6 }}>
            <div className={cx(classes.imageWrapper, { [classes.animate]: hasAnimated })}>
              <img 
                src={fotoOracao} 
                alt="Momento de oração na Igreja Batista Maranatha" 
                className={classes.image} 
              />
            </div>
          </Grid.Col>
          
          <Grid.Col span={{ base: 12, md: 6 }}>
            <div className={cx(classes.content, { [classes.animate]: hasAnimated })}>
              <Text className={classes.subtitle}>Nossa Essência</Text>
              
              <Title className={classes.title}>
                Um lugar para encontrar Deus e viver em comunidade.
              </Title>
              
              <Text className={classes.description}>
                Nosso maior desejo é que você conheça Jesus de perto, cresça espiritualmente e descubra o propósito que Ele tem para a sua vida. Aqui na Maranatha, você não é apenas um visitante, mas parte de uma família que busca a presença de Deus com adoração genuína e serviço dedicado.
              </Text>
              
              <Button
                variant="gradient"
                gradient={{ from: 'vibe-purple.5', to: 'vibe-purple.8', deg: 135 }}
                size="lg"
                radius="md"
                w={{ base: '100%', sm: 'auto' }}
                className={classes.button}
                onClick={() => navigate({ to: '/sobre' as never })}
              >
                Conheça Nossa História
              </Button>
            </div>
          </Grid.Col>

        </Grid>
      </Container>
    </section>
  );
}