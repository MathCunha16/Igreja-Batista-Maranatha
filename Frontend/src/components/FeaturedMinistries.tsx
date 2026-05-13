import { useState } from 'react';
import { Container, Grid, Text, Title, Card, Overlay } from '@mantine/core';
import { useIntersection } from '@mantine/hooks';
import { useNavigate } from '@tanstack/react-router';
import cx from 'clsx';
import classes from './FeaturedMinistries.module.css';
import kids_ministry_background from '../assets/kids_ministry_background.webp';
import casais_ministry_background from '../assets/casais_ministry_background.webp';
import jovens_ministry_background from '../assets/jovens_ministry_background.webp';
import louvor_ministry_background from '../assets/louvor_ministry_background.webp';
import midia_ministry_background from '../assets/midia_ministry_background.webp';
import outros_ministry_background from '../assets/outros_ministry_background.webp';

const ministries = [
  {
    title: 'Kids',
    description: 'Um espaço de amor e aprendizado da Palavra de Deus para as nossas crianças, de forma lúdica.',
    image: kids_ministry_background,
    imagePosition: 'center 20%',
  },
  {
    title: 'Casais',
    description: 'Edificando lares e fortalecendo casamentos alicerçados na Palavra de Deus.',
    image: casais_ministry_background,
    imagePosition: 'center 20%',
  },
  {
    title: 'Jovens',
    description: 'Despertando a juventude para viver um propósito intenso e verdadeiro com Cristo.',
    image: jovens_ministry_background,
  },
  {
    title: 'Louvor',
    description: 'Adoração genuína que nos aproxima do coração de Deus em todos os momentos.',
    image: louvor_ministry_background,
    imagePosition: 'center 20%',
  },
  {
    title: 'Mídia',
    description: 'Levando a mensagem transformadora do Evangelho através de tecnologia e comunicação.',
    image: midia_ministry_background,
    imagePosition: 'center 10%',
  },
  {
    title: 'Outros',
    description: 'Conheça nossos outros trabalhos dedicados a servir a Deus e à nossa comunidade.',
    image: outros_ministry_background,
    imagePosition: 'center 10%',
    link: '/ministerios',
  },
];

export function FeaturedMinistries() {
  const navigate = useNavigate();
  const { ref: headerRef, entry: headerEntry } = useIntersection({
    rootMargin: '-100px 0px',
  });

  const { ref: cardsRef, entry: cardsEntry } = useIntersection({
    rootMargin: '-100px 0px',
  });

  const [headerAnimated, setHeaderAnimated] = useState(false);
  const [cardsAnimated, setCardsAnimated] = useState(false);

  if (headerEntry?.isIntersecting && !headerAnimated) {
    setHeaderAnimated(true);
  }

  if (cardsEntry?.isIntersecting && !cardsAnimated) {
    setCardsAnimated(true);
  }

  const cards = ministries.map((ministry, index) => (
    <Grid.Col span={{ base: 12, sm: 6, md: 4 }} key={ministry.title}>
      <div 
        className={cx(classes.cardWrapper, { [classes.animate]: cardsAnimated })}
        style={{ transitionDelay: cardsAnimated ? `${index * 0.15}s` : '0s' }}
      >
      <Card
        p="0"
        shadow="md"
        className={classes.card}
        radius="md"
        onClick={() => ministry.link && navigate({ to: ministry.link as never })}
        style={{ cursor: ministry.link ? 'pointer' : 'default' }}
      >
        <div
          className={classes.image}
          style={{ 
            backgroundImage: `url(${ministry.image})`,
            backgroundPosition: ministry.imagePosition || 'center'
          }}
        />
        <Overlay
          gradient="linear-gradient(180deg, rgba(0, 0, 0, 0) 0%, rgba(0, 0, 0, 0.9) 100%)"
          opacity={1}
          zIndex={1}
          className={classes.overlay}
        />

        <div className={classes.content}>
          <Text className={classes.title} fw={700}>
            {ministry.title}
          </Text>
          <Text className={classes.description}>
            {ministry.description}
          </Text>
        </div>
      </Card>
      </div>
    </Grid.Col>
  ));

  return (
    <section className={classes.wrapper}>
      <Container size="lg">
        <div ref={headerRef} className={cx(classes.header, { [classes.animate]: headerAnimated })}>
          <Text className={classes.subtitle}>Conheça Nossa Igreja</Text>
          <Title className={classes.mainTitle}>Nossos Ministérios</Title>
        </div>
        <Grid gutter="xl" ref={cardsRef}>
          {cards}
        </Grid>
      </Container>
    </section>
  );
}
