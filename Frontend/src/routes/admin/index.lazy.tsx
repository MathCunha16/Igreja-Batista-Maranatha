import { createLazyFileRoute } from '@tanstack/react-router';
import { Title, Text, Paper, Center, Stack, Alert } from '@mantine/core';
import { IconBarrierBlock, IconInfoCircle } from '@tabler/icons-react';

export const Route = createLazyFileRoute('/admin/')({
  component: AdminDashboard,
});

function AdminDashboard() {
  return (
    <div>
      <Title order={2} mb="xl" c="white">Dashboard Administrativo</Title>
      
      <Alert 
        variant="light" 
        color="vibe-purple" 
        title="Aviso de Navegação" 
        icon={<IconInfoCircle />} 
        mb="xl"
      >
        Utilize o menu lateral para gerenciar e navegar entre as entidades do sistema.
      </Alert>

      <Paper p="xl" radius="md" withBorder bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)', borderStyle: 'dashed' }}>
        <Center>
          <Stack align="center" gap="xs">
            <IconBarrierBlock size={48} color="var(--mantine-color-vibe-purple-5)" stroke={1.5} />
            <Title order={3} c="gray.3" mt="sm">Em Construção</Title>
            <Text c="dimmed" ta="center" maw={500}>
              Em breve, este painel exibirá métricas detalhadas, gráficos de engajamento e resumos rápidos das atividades da igreja.
            </Text>
          </Stack>
        </Center>
      </Paper>
    </div>
  );
}
