import { AppShell, Burger, Group, NavLink, Title, UnstyledButton, Text, Avatar, Button, ScrollArea } from '@mantine/core';
import { useDisclosure } from '@mantine/hooks';
import { Outlet, useLocation, useNavigate } from '@tanstack/react-router';
import { IconVideo, IconLayoutDashboard, IconLogout, IconArrowLeft, IconMusic, IconHeartHandshake, IconBell, IconUsersGroup, IconBuildingChurch, IconCalendarEvent, IconQrcode, IconPhoto } from '@tabler/icons-react';
import { useUserProfile } from '@/features/users/hooks/useUserProfile';


const navData = [
  { icon: IconLayoutDashboard, label: 'Dashboard', to: '/admin' },
  { icon: IconVideo, label: 'Cultos', to: '/admin/cultos' },
  { icon: IconMusic, label: 'Músicas', to: '/admin/musicas' },
  { icon: IconBell, label: 'Avisos', to: '/admin/avisos' },
  { icon: IconPhoto, label: 'Albuns', to: '/admin/galeria' },
  { icon: IconHeartHandshake, label: 'Orações', to: '/admin/oracao' },
  { icon: IconUsersGroup, label: 'Usuários', to: '/admin/usuarios' },
  { icon: IconBuildingChurch, label: 'Ministérios', to: '/admin/ministerios' },
  // Future endpoints
  { icon: IconCalendarEvent, label: 'Eventos', to: '/admin/eventos' },
  { icon: IconQrcode, label: 'Check-in', to: '/admin/scanner' },
];

export function AdminLayout() {
  const [opened, { toggle, close }] = useDisclosure();
  const { data: user } = useUserProfile();
  const location = useLocation();
  const navigate = useNavigate();

  if (!user || user.role !== 'ADMIN') {
    return null; // The router beforeLoad handles the actual redirect
  }

  return (
    <AppShell
      header={{ height: 60 }}
      navbar={{
        width: 280,
        breakpoint: 'sm',
        collapsed: { mobile: !opened },
      }}
      padding="md"
    >
      <AppShell.Header>
        <Group h="100%" px="md" justify="space-between">
          <Group>
            <Burger opened={opened} onClick={toggle} hiddenFrom="sm" size="sm" />
            <Title order={3} c="vibe-purple">Maranatha Admin</Title>
          </Group>
          <Button 
            variant="subtle" 
            color="gray" 
            leftSection={<IconArrowLeft size={16} />}
            visibleFrom="sm"
            onClick={() => navigate({ to: '/' })}
          >
            Voltar ao Site
          </Button>
        </Group>
      </AppShell.Header>

      <AppShell.Navbar p="md">
        <AppShell.Section grow component={ScrollArea} offsetScrollbars>
          {navData.map((item) => (
            <NavLink
              key={item.label}
              label={item.label}
              leftSection={<item.icon size="1.2rem" stroke={1.5} />}
              active={location.pathname === item.to || location.pathname.startsWith(`${item.to}/`)}
              color="vibe-purple"
              variant="light"
              style={{ borderRadius: 'var(--mantine-radius-md)', marginBottom: 4 }}
              onClick={() => {
                navigate({ to: item.to as never });
                close();
              }}
            />
          ))}
        </AppShell.Section>
        
        <AppShell.Section>
          <Group p="md" mt="xl" style={{ borderTop: '1px solid var(--mantine-color-dark-6)' }}>
            <Avatar src={user.profileImageUrl} radius="xl" color="vibe-purple" />
            <div style={{ flex: 1 }}>
              <Text size="sm" fw={500}>{user.fullName}</Text>
              <Text c="dimmed" size="xs">Administrador</Text>
            </div>
          </Group>
          <UnstyledButton 
            style={{ 
              width: '100%', 
              padding: '10px 16px', 
              borderRadius: 'var(--mantine-radius-md)',
              display: 'flex',
              alignItems: 'center',
              gap: 12,
              color: 'var(--mantine-color-red-6)'
            }}
            onClick={() => navigate({ to: '/' })}
          >
            <IconLogout size="1.2rem" />
            <Text size="sm" fw={500}>Sair do Painel</Text>
          </UnstyledButton>
        </AppShell.Section>
      </AppShell.Navbar>

      <AppShell.Main bg="dark.8">
        <Outlet />
      </AppShell.Main>
    </AppShell>
  );
}
