import { createLazyFileRoute } from '@tanstack/react-router';
import { lazy, Suspense } from 'react';
import { HeaderMenu } from '@/components/HeaderMenu';
import { Footer } from '@/components/Footer';
import { Container, Title, Text, Center, Loader } from '@mantine/core';
import classes from './avisos.module.css';

export const Route = createLazyFileRoute('/avisos/')({
  component: AvisosPage,
});

const NoticesFeed = lazy(() =>
  import('@/features/notices/components/NoticesFeed').then((m) => ({
    default: m.NoticesFeed,
  }))
);

function AvisosPage() {
  return (
    <>
      <HeaderMenu />

      <main>
        {/* Cinematic header */}
        <div className={classes.pageHero}>
          <div className={classes.heroGlow} />
          <Container size="md" style={{ position: 'relative', zIndex: 1 }}>
            <Text className={classes.eyebrow}>Igreja Batista Maranatha</Text>
            <Title className={classes.pageTitle}>Avisos & Comunicados</Title>
            <Text className={classes.pageSubtitle}>
              Fique por dentro de tudo que está acontecendo na nossa comunidade.
            </Text>
          </Container>
          <div className={classes.heroDivider} />
        </div>

        {/* Feed */}
        <Container size="md" py="xl">
          <Suspense
            fallback={
              <Center py={80}>
                <Loader color="vibe-purple" type="bars" />
              </Center>
            }
          >
            <NoticesFeed />
          </Suspense>
        </Container>
      </main>

      <Footer />
    </>
  );
}
