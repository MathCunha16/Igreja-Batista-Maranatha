import { createLazyFileRoute, useNavigate } from '@tanstack/react-router';
import { lazy, Suspense } from 'react';
import { HeaderMenu } from '@/components/HeaderMenu';
import { Footer } from '@/components/Footer';
import {
  Container, Title, Text, Stack, Tabs, Center,
  Loader, Button, Alert, Group,
} from '@mantine/core';
import { IconHeartHandshake, IconLock, IconList, IconLogin } from '@tabler/icons-react';
import { useUserProfile } from '@/features/users/hooks/useUserProfile';
import { PrayerRequestForm } from '@/features/prayer-requests/components/PrayerRequestForm';
import heroClasses from '@/components/PageHero.module.css';

const PublicPrayerFeed = lazy(() =>
  import('@/features/prayer-requests/components/PublicPrayerFeed').then((m) => ({
    default: m.PublicPrayerFeed,
  }))
);
const MyPrayerFeed = lazy(() =>
  import('@/features/prayer-requests/components/MyPrayerFeed').then((m) => ({
    default: m.MyPrayerFeed,
  }))
);

export const Route = createLazyFileRoute('/oracao/')({
  component: OracaoPage,
});

function OracaoPage() {
  const { data: user } = useUserProfile();
  const isLoggedIn = !!user;
  const navigate = useNavigate();

  return (
    <>
      <HeaderMenu />

      <main style={{ minHeight: 'calc(100vh - 300px)' }}>
        <div className={heroClasses.pageHero}>
          <div className={heroClasses.heroGlow} />
          <Container size="md" style={{ position: 'relative', zIndex: 1 }}>
            <Stack align="center" gap="md">
            <div
              style={{
                width: 72,
                height: 72,
                borderRadius: '50%',
                background: 'linear-gradient(135deg, var(--mantine-color-vibe-purple-7), var(--mantine-color-vibe-purple-4))',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                boxShadow: '0 0 30px rgba(172,88,233,0.3)',
              }}
            >
              <IconHeartHandshake size={36} color="white" />
            </div>
            <Title
              order={1}
              ta="center"
              className={heroClasses.title}
            >
              Pedidos de <span className={heroClasses.highlight}>Oração</span>
            </Title>
            <Text className={heroClasses.subtitle} ta="center">
              Compartilhe o que está no seu coração. Nossa comunidade estará intercedendo por você.
            </Text>
            </Stack>
          </Container>
          <div className={heroClasses.heroDivider} />
        </div>

        <Container size="lg" py="xl">

          {/* Form */}
          <PrayerRequestForm isLoggedIn={isLoggedIn} />

          {/* Feed Section */}
          <Stack mt={48} gap="xl">
            {isLoggedIn ? (
              <Tabs defaultValue="publico" color="vibe-purple">
                <Tabs.List mb="xl">
                  <Tabs.Tab value="publico" leftSection={<IconList size={16} />}>
                    Feed da Comunidade
                  </Tabs.Tab>
                  <Tabs.Tab value="meus" leftSection={<IconLock size={16} />}>
                    Meus Pedidos
                  </Tabs.Tab>
                </Tabs.List>

                <Tabs.Panel value="publico">
                  <Suspense fallback={<Center py="xl"><Loader color="vibe-purple" type="bars" /></Center>}>
                    <PublicPrayerFeed />
                  </Suspense>
                </Tabs.Panel>

                <Tabs.Panel value="meus">
                  <Suspense fallback={<Center py="xl"><Loader color="vibe-purple" type="bars" /></Center>}>
                    <MyPrayerFeed />
                  </Suspense>
                </Tabs.Panel>
              </Tabs>
            ) : (
              <Alert
                icon={<IconLogin size={20} />}
                color="vibe-purple"
                variant="light"
                radius="lg"
                p="xl"
              >
                <Group justify="space-between" wrap="nowrap">
                  <Stack gap={4}>
                    <Text fw={600} size="md">Feed de Orações da Comunidade</Text>
                    <Text size="sm" c="dimmed">
                      Faça login ou crie uma conta para acessar o feed de pedidos públicos da nossa comunidade e acompanhar seus próprios pedidos.
                    </Text>
                  </Stack>
                  <Group gap="xs" style={{ flexShrink: 0 }}>
                    <Button variant="filled" color="vibe-purple" radius="md" size="sm" onClick={() => navigate({ to: '/login' })}>
                      Entrar
                    </Button>
                    <Button variant="outline" color="vibe-purple" radius="md" size="sm" onClick={() => navigate({ to: '/register' })}>
                      Cadastrar
                    </Button>
                  </Group>
                </Group>
              </Alert>
            )}
          </Stack>

        </Container>
      </main>

      <Footer />
    </>
  );
}
