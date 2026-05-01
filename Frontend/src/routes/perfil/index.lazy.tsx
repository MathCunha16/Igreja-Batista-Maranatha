import { createLazyFileRoute, redirect } from '@tanstack/react-router';
import { lazy, Suspense } from 'react';
import { HeaderMenu } from '@/components/HeaderMenu';
import { Footer } from '@/components/Footer';
import { Container, Title, Center, Loader, Text } from '@mantine/core';
import { IconUser } from '@tabler/icons-react';
import classes from './perfil.module.css';

export const Route = createLazyFileRoute('/perfil/')({
  component: PerfilPage,
});

const UserProfileCard = lazy(() =>
  import('@/features/users/components/UserProfileCard').then((m) => ({
    default: m.UserProfileCard,
  }))
);

function PerfilPage() {
  return (
    <>
      <HeaderMenu />

      <main>
        <div className={classes.pageHero}>
          <div className={classes.heroGlow} />
          <Container size="md" style={{ position: 'relative', zIndex: 1 }}>
            <Text className={classes.eyebrow}>Minha Conta</Text>
            <Title className={classes.pageTitle}>Meu Perfil</Title>
            <Text className={classes.pageSubtitle}>
              Gerencie suas informações pessoais e preferências de conta.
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
            <UserProfileCard />
          </Suspense>
        </Container>
      </main>

      <Footer />
    </>
  );
}
