import { createLazyFileRoute } from '@tanstack/react-router';
import { lazy, Suspense } from 'react';
import { HeaderMenu } from '@/components/HeaderMenu';
import { Footer } from '@/components/Footer';
import { Container, Title, Center, Loader, Text } from '@mantine/core';
import classes from './perfil.module.css';

export const Route = createLazyFileRoute('/perfil/ministerios')({
  component: MyMinistriesPage,
});

const MyMinistries = lazy(() =>
  import('@/features/ministries/components/MyMinistries').then((m) => ({
    default: m.MyMinistries,
  }))
);

function MyMinistriesPage() {
  return (
    <>
      <HeaderMenu />

      <main>
        <div className={classes.pageHero}>
          <div className={classes.heroGlow} />
          <Container size="md" style={{ position: 'relative', zIndex: 1 }}>
            <Text className={classes.eyebrow}>Meus Ministérios</Text>
            <Title className={classes.pageTitle}>Ministérios que Participo</Title>
            <Text className={classes.pageSubtitle}>
              Visualize e acesse os ministérios da igreja que você faz parte.
            </Text>
          </Container>
          <div className={classes.heroDivider} />
        </div>

        <Container size="md" py="xl">
          <Suspense
            fallback={
              <Center py={80}>
                <Loader color="vibe-purple" type="bars" />
              </Center>
            }
          >
            <MyMinistries />
          </Suspense>
        </Container>
      </main>

      <Footer />
    </>
  );
}
