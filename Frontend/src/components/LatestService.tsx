import { Container, Grid, Text, Title, Loader, Center } from '@mantine/core';
import { IconPlayerPlayFilled } from '@tabler/icons-react';
import { Link } from '@tanstack/react-router';
import { useQuery } from '@tanstack/react-query';
import { cultosApi } from '@/features/cultos/api/cultosApi';
import classes from './LatestService.module.css';

export function LatestService() {
  const { data, isLoading } = useQuery({
    queryKey: ['cultos', 'latest'],
    queryFn: () => cultosApi.getAll(0, 1),
  });

  if (isLoading) {
    return (
      <section className={classes.wrapper}>
        <Center py="xl" my="xl">
          <Loader color="vibe-purple" />
        </Center>
      </section>
    );
  }

  const latestCulto = data?.content[0];

  if (!latestCulto) {
    return null; // Don't show the section if there are no cultos
  }

  // Use a placeholder if there is no thumbnail
  const imageSrc = latestCulto.thumbnailUrl || 'https://placehold.co/1280x720/1A1A1A/E3BFF7?text=Culto';

  return (
    <section className={classes.wrapper}>
      <Container size="lg" className={classes.inner}>
        <div className={classes.header}>
          <Text className={classes.sectionSubtitle}>Nossos Cultos</Text>
          <Title className={classes.sectionMainTitle}>Culto em Destaque</Title>
        </div>

        <Grid gutter={50} align="center">
          
          <Grid.Col span={{ base: 12, md: 5 }}>
            <Title className={classes.title}>
              {latestCulto.title}
            </Title>
            <Text className={classes.description} lineClamp={4}>
              {latestCulto.description || "Não pôde estar conosco presencialmente? Não se preocupe! Deus tem uma palavra especial para o seu coração hoje. Assista ao nosso último culto ministrado em nossa igreja."}
            </Text>
          </Grid.Col>

          <Grid.Col span={{ base: 12, md: 7 }}>
            <Link to="/cultos/$cultoId" params={{ cultoId: latestCulto.id }} style={{ textDecoration: 'none' }}>
              <div className={classes.imageWrapper}>
                <img 
                  src={imageSrc} 
                  alt={`Thumbnail do culto ${latestCulto.title}`} 
                  className={classes.thumbnailImage} 
                />
                <div className={classes.playOverlay}>
                  <div className={classes.playButton}>
                    <IconPlayerPlayFilled size={36} className={classes.playIcon} />
                  </div>
                </div>
              </div>
            </Link>
          </Grid.Col>

        </Grid>
      </Container>
    </section>
  );
}
