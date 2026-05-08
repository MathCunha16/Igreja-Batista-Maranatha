import React, { useState } from 'react';
import { Container, Title, Text, Box, Group, Alert, Button, Card, Avatar } from '@mantine/core';
import { IconQrcode, IconCheck, IconAlertCircle } from '@tabler/icons-react';
import { Scanner } from '@yudiel/react-qr-scanner';
import { useCheckInRegistration } from '../hooks/useRegistrations';
import type { RegistrationViewResponse } from '../types';

export const AdminScanner: React.FC = () => {
  const [scannedResult, setScannedResult] = useState<RegistrationViewResponse | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [paused, setPaused] = useState(false);

  const checkInMutation = useCheckInRegistration();

  const handleScan = (text: string) => {
    if (paused) return;
    setPaused(true);
    setErrorMsg(null);
    setScannedResult(null);

    checkInMutation.mutate(text, {
      onSuccess: (data) => {
        setScannedResult(data);
        // Will auto-resume if they click 'Escanear Próximo'
      },
      onError: (err: unknown) => {
        const error = err as { payload?: { message?: string } };
        const msg = error?.payload?.message || 'Erro ao realizar check-in do ingresso.';
        setErrorMsg(msg);
      }
    });
  };

  const handleResume = () => {
    setScannedResult(null);
    setErrorMsg(null);
    setPaused(false);
  };

  return (
    <Container size="sm" py="xl">
      <Group mb="lg">
        <IconQrcode size={28} style={{ color: 'var(--mantine-color-vibe-purple-4)' }} />
        <Title order={2} c="white">Scanner de Check-in</Title>
      </Group>

      <Text c="dimmed" mb="xl">
        Aponte a câmera para o QR Code do ingresso do membro para realizar o check-in automático.
      </Text>

      <Box pos="relative" style={{ overflow: 'hidden', borderRadius: '16px', border: '1px solid var(--mantine-color-dark-4)' }}>
        {!paused && (
          <Scanner
            onScan={(result) => {
              if (result?.length > 0 && result[0]?.rawValue) {
                handleScan(result[0].rawValue);
              }
            }}
            onError={(error) => console.error(error)}
            styles={{ container: { width: '100%', aspectRatio: '1/1' } }}
            components={{
              onOff: true,
              torch: true,
              zoom: true,
              finder: true
            }}
          />
        )}

        {paused && checkInMutation.isPending && (
          <Box p="xl" ta="center" bg="dark.8" style={{ minHeight: 300, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
            <Text>Processando...</Text>
          </Box>
        )}

        {paused && !checkInMutation.isPending && (
          <Box p="xl" bg="dark.8" style={{ minHeight: 300, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center' }}>
            {scannedResult && (
              <Card radius="md" withBorder style={{ width: '100%', borderColor: 'var(--mantine-color-green-8)' }} bg="dark.7">
                <Group justify="center" mb="md">
                  <IconCheck size={48} color="var(--mantine-color-green-5)" />
                </Group>
                <Title order={3} ta="center" c="green.4" mb="xs">Check-in Realizado!</Title>
                
                <Group gap="sm" justify="center" mb="md">
                  <Avatar src={scannedResult.profileImageUrl} size={40} radius="xl" />
                  <div>
                    <Text fw={600} c="white">{scannedResult.fullName}</Text>
                    <Text size="xs" c="dimmed">{scannedResult.userId.slice(0,8)}</Text>
                  </div>
                </Group>
                
                <Group justify="space-between" mt="md">
                  <Text size="sm" c="dimmed">Ingresso</Text>
                  <Text size="sm" fw={500} c="white">#{scannedResult.id.slice(0,8).toUpperCase()}</Text>
                </Group>
              </Card>
            )}

            {errorMsg && (
              <Alert icon={<IconAlertCircle size={24} />} title="Falha no Check-in" color="red" variant="filled" style={{ width: '100%' }}>
                {errorMsg}
              </Alert>
            )}

            <Button mt="xl" size="md" fullWidth variant="light" onClick={handleResume} leftSection={<IconQrcode size={20} />}>
              Escanear Próximo
            </Button>
          </Box>
        )}
      </Box>
    </Container>
  );
};
