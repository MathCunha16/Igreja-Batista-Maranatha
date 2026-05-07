import React, { Suspense, useState, useEffect } from 'react';
import {
  Container,
  Title,
  Text,
  Badge,
  Group,
  Button,
  Card,
  Skeleton,
  Modal,
  Alert,
  Stack,
  Divider,
  Box,
  ActionIcon,
  Anchor,
} from '@mantine/core';
import {
  IconTicket,
  IconQrcode,
  IconX,
  IconAlertCircle,
  IconCalendar,
  IconClockHour4,
  IconCheck,
} from '@tabler/icons-react';
import { useNavigate } from '@tanstack/react-router';
import { useQuery } from '@tanstack/react-query';
import { useMyRegistrations, useCancelRegistration } from '../hooks/useRegistrations';
import { registrationsApi } from '../api/registrationsApi';
import { eventsApi } from '@/features/events/api/eventsApi';
import type { RegistrationViewResponse } from '../types';
import { registrationStatusLabel, registrationStatusColor } from '../types';
import { notifications } from '@mantine/notifications';
import classes from './MyRegistrations.module.css';

const formatDate = (iso: string) =>
  new Date(iso).toLocaleString('pt-BR', { dateStyle: 'medium', timeStyle: 'short' });

const RegistrationCard: React.FC<{ registration: RegistrationViewResponse; onCancel: (id: string) => void; isCanceling: boolean }> = ({
  registration,
  onCancel,
  isCanceling,
}) => {
  const navigate = useNavigate();
  const [qrSrc, setQrSrc] = useState<string | null>(null);
  const [loadingQr, setLoadingQr] = useState(false);
  const [qrOpened, setQrOpened] = useState(false);

  // Fetch Event Name
  const { data: eventData, isLoading: loadingEvent } = useQuery({
    queryKey: ['events', registration.eventId],
    queryFn: () => eventsApi.getById(registration.eventId),
    staleTime: 1000 * 60 * 5,
  });

  const handleShowQr = async () => {
    if (qrSrc) { setQrOpened(true); return; }
    setLoadingQr(true);
    try {
      const blob = await registrationsApi.getQrCode(registration.id);
      setQrSrc(URL.createObjectURL(blob));
      setQrOpened(true);
    } catch {
      notifications.show({ title: 'Erro', message: 'Não foi possível carregar o QR Code.', color: 'red' });
    } finally {
      setLoadingQr(false);
    }
  };

  const canCancel = (registration.status === 'PENDING' || registration.status === 'PAID') && !registration.checkInTime;
  const canShowQr = registration.status === 'PAID';
  const isPaid = registration.pricePaid > 0;

  return (
    <>
      <Card className={classes.card}>
        <div className={classes.cardAccent} data-status={registration.status} />

        <Group justify="space-between" align="flex-start" mb="md">
          <Group gap="xs">
            <IconTicket size={20} style={{ color: 'var(--mantine-color-vibe-purple-4)' }} />
            <Box>
              <Text fw={600} c="white" size="sm" lh={1.2}>
                Ingresso #{registration.id.slice(0, 8).toUpperCase()}
              </Text>
              {loadingEvent ? (
                <Skeleton height={12} mt={4} width={120} />
              ) : (
                <Text size="xs" c="vibe-purple.3" mt={2} fw={500}>
                  {eventData?.title}
                </Text>
              )}
            </Box>
          </Group>
          <Badge color={registrationStatusColor[registration.status]} variant="light" size="sm">
            {registrationStatusLabel[registration.status]}
          </Badge>
        </Group>

        <Stack gap="xs" mb="md">
          <Group gap="xs">
            <IconCalendar size={14} style={{ color: 'var(--mantine-color-dimmed)' }} />
            <Text size="xs" c="dimmed">Inscrito em {formatDate(registration.createdAt)}</Text>
          </Group>
          {isPaid && (
            <Group gap="xs">
              <IconClockHour4 size={14} style={{ color: 'var(--mantine-color-dimmed)' }} />
              <Text size="xs" c="dimmed">
                Valor: <b>{new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(registration.pricePaid)}</b>
              </Text>
            </Group>
          )}
          {!isPaid && (
            <Text size="xs" c="dimmed">Ingresso: <b>Gratuito</b></Text>
          )}
          {registration.checkInTime && (
            <Badge color="green" variant="light" size="sm" mt={4} leftSection={<IconCheck size={12} />}>
              Check-in Realizado
            </Badge>
          )}
        </Stack>

        {registration.status === 'PENDING' && isPaid && (
          <Alert color="yellow" variant="light" size="sm" mb="md">
            Pagamento PIX pendente. Verifique as instruções ou acesse a página de pagamento.
          </Alert>
        )}

        <Group justify="flex-end" gap="xs">
          {registration.status === 'PENDING' && isPaid && registration.billingId && (
            <Button
              size="xs"
              variant="filled"
              color="yellow.6"
              c="dark.9"
              leftSection={<IconQrcode size={14} />}
              onClick={() => navigate({ to: '/pagamento/$billingId', params: { billingId: registration.billingId! } })}
            >
              Pagar PIX
            </Button>
          )}
          {canShowQr && (
            <Button
              size="xs"
              variant="light"
              color="vibe-purple"
              leftSection={<IconQrcode size={14} />}
              onClick={handleShowQr}
              loading={loadingQr}
            >
              QR Code
            </Button>
          )}
          {canCancel && (
            <Button
              size="xs"
              variant="light"
              color="red"
              leftSection={<IconX size={14} />}
              onClick={() => onCancel(registration.id)}
              loading={isCanceling}
            >
              {isPaid ? 'Solicitar Reembolso' : 'Cancelar'}
            </Button>
          )}
        </Group>
      </Card>

      {/* QR Code modal */}
      <Modal opened={qrOpened} onClose={() => setQrOpened(false)} title="Seu QR Code de Entrada" centered>
        <Stack align="center" gap="md">
          {qrSrc && <img src={qrSrc} alt="QR Code do ingresso" style={{ width: 240, height: 240, borderRadius: 12 }} />}
          <Text size="sm" c="dimmed" ta="center">
            Apresente este QR Code na entrada do evento para realizar o check-in.
          </Text>
          <Button fullWidth variant="light" onClick={() => setQrOpened(false)}>Fechar</Button>
        </Stack>
      </Modal>
    </>
  );
};

const MyRegistrationsList: React.FC = () => {
  const { data } = useMyRegistrations();
  const cancelMutation = useCancelRegistration();
  const [cancelTarget, setCancelTarget] = useState<RegistrationViewResponse | null>(null);
  const [cooldown, setCooldown] = useState(0);

  // Countdown timer for Refund requests
  useEffect(() => {
    let timer: NodeJS.Timeout;
    if (cancelTarget && cooldown > 0) {
      timer = setTimeout(() => setCooldown(cooldown - 1), 1000);
    }
    return () => clearTimeout(timer);
  }, [cancelTarget, cooldown]);

  const handleOpenCancel = (id: string) => {
    const target = data.content.find(r => r.id === id);
    if (target) {
      setCancelTarget(target);
      // Only require cooldown if paid and not just pending (refund requires confirmation)
      if (target.pricePaid > 0 && target.status === 'PAID') {
        setCooldown(5);
      } else {
        setCooldown(0);
      }
    }
  };

  const handleCancelConfirm = () => {
    if (!cancelTarget) return;
    cancelMutation.mutate(cancelTarget.id, {
      onSuccess: () => {
        notifications.show({
          title: cancelTarget.pricePaid > 0 ? 'Reembolso Solicitado' : 'Inscrição cancelada',
          message: cancelTarget.pricePaid > 0
            ? 'Sua solicitação de reembolso foi enviada e será processada em breve.'
            : 'Sua inscrição foi cancelada com sucesso.',
          color: 'orange',
        });
        setCancelTarget(null);
      },
      onError: (err: unknown) => {
        const e = err as { payload?: { message?: string } };
        notifications.show({
          title: 'Erro na operação',
          message: e.payload?.message || 'Não foi possível completar a operação. O prazo pode ter expirado.',
          color: 'red',
        });
        setCancelTarget(null);
      },
    });
  };

  if (data.content.length === 0) {
    return (
      <Box ta="center" py={60}>
        <IconTicket size={48} style={{ color: 'var(--mantine-color-dimmed)', marginBottom: 16 }} />
        <Text c="dimmed" size="lg">Você ainda não possui inscrições em eventos.</Text>
        <Anchor href="/eventos" mt="md" display="block">Ver eventos disponíveis</Anchor>
      </Box>
    );
  }

  return (
    <>
      <div className={classes.grid}>
        {data.content.map(reg => (
          <RegistrationCard
            key={reg.id}
            registration={reg}
            onCancel={handleOpenCancel}
            isCanceling={cancelMutation.isPending && cancelTarget?.id === reg.id}
          />
        ))}
      </div>

      {/* Cancel/Refund confirmation modal */}
      <Modal
        opened={!!cancelTarget}
        onClose={() => setCancelTarget(null)}
        title={cancelTarget && cancelTarget.pricePaid > 0 ? 'Solicitar Reembolso' : 'Cancelar Inscrição'}
        centered
      >
        <Alert icon={<IconAlertCircle size={18} />} color="orange" variant="light" mb="lg">
          {cancelTarget && cancelTarget.pricePaid > 0 ? (
            <>
              Ao solicitar o reembolso, sua vaga será liberada imediatamente.
              <br/><br/>
              <b>Atenção:</b> O estorno só é possível se solicitado com até 48 horas de antecedência do evento. Confirma que deseja prosseguir?
            </>
          ) : (
            'Ao cancelar, sua vaga será liberada e você não terá mais acesso ao evento.'
          )}
        </Alert>
        <Group justify="flex-end">
          <Button variant="default" onClick={() => setCancelTarget(null)}>Voltar</Button>
          <Button 
            color="red" 
            onClick={handleCancelConfirm} 
            loading={cancelMutation.isPending}
            disabled={cooldown > 0}
          >
            {cooldown > 0 
              ? `Aguarde ${cooldown}s` 
              : (cancelTarget && cancelTarget.pricePaid > 0 ? 'Solicitar Reembolso' : 'Cancelar Inscrição')
            }
          </Button>
        </Group>
      </Modal>
    </>
  );
};

import { Navigate } from '@tanstack/react-router';
import { useAuthStore } from '@/store/useAuthStore';

export const MyRegistrations: React.FC = () => {
  const { accessToken } = useAuthStore();

  if (!accessToken) {
    return <Navigate to="/login" />;
  }

  return (
    <Container size="lg" py="xl">
      <Group mb="xl">
        <IconTicket size={28} style={{ color: 'var(--mantine-color-vibe-purple-4)' }} />
        <Title order={2} c="white">Meus Ingressos</Title>
      </Group>
      <Divider mb="xl" />
      <Suspense fallback={
        <Stack gap="md">
          {[1,2,3].map(i => <Skeleton key={i} height={160} radius="md" />)}
        </Stack>
      }>
        <MyRegistrationsList />
      </Suspense>
    </Container>
  );
};
