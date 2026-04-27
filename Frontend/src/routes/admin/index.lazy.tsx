import { createLazyFileRoute } from '@tanstack/react-router';
import { Title, Text, Paper, SimpleGrid } from '@mantine/core';

export const Route = createLazyFileRoute('/admin/')({
  component: AdminDashboard,
});

function AdminDashboard() {
  return (
    <div>
      <Title order={2} mb="xl" c="white">Dashboard Administrativo</Title>
      
      <SimpleGrid cols={{ base: 1, sm: 2, md: 3 }}>
        <Paper p="xl" radius="md" withBorder bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
          <Text size="xl" fw={700} c="vibe-purple">Bem-vindo!</Text>
          <Text size="sm" c="dimmed" mt="sm">
            Utilize o menu lateral para gerenciar as entidades do sistema.
          </Text>
        </Paper>
      </SimpleGrid>
    </div>
  );
}
