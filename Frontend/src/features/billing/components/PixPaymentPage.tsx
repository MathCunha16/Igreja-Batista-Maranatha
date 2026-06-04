import React, { useState, useEffect, Suspense } from 'react';
import {
  Container, Text, Button, Group, CopyButton, Tooltip,
  ActionIcon, Loader, ThemeIcon, Badge
} from '@mantine/core';
import { useNavigate } from '@tanstack/react-router';
import {
  IconCheck, IconCopy, IconArrowLeft, IconQrcode,
  IconClockHour4, IconCircleCheckFilled, IconAlertCircleFilled
} from '@tabler/icons-react';
import { useBillingStatus, usePixData } from '../hooks/useBilling';
import classes from './PixPaymentPage.module.css';

// ─── Countdown timer ───────────────────────────────────────────────────────────
function useCountdown(expirationDate: string) {
  const [remaining, setRemaining] = useState<number>(
    () => Math.max(0, new Date(expirationDate).getTime() - Date.now())
  );

  useEffect(() => {
    const interval = setInterval(() => {
      setRemaining(Math.max(0, new Date(expirationDate).getTime() - Date.now()));
    }, 1000);
    return () => clearInterval(interval);
  }, [expirationDate]);

  const totalSec = Math.floor(remaining / 1000);
  const days = Math.floor(totalSec / (3600 * 24));
  const hours = Math.floor((totalSec % (3600 * 24)) / 3600);
  const minutes = Math.floor((totalSec % 3600) / 60);
  const seconds = totalSec % 60;
  return { days, hours, minutes, seconds, expired: remaining === 0 };
}

// ─── Paid Success Overlay ──────────────────────────────────────────────────────
interface PaidStateProps {
  amount: number;
  onContinue: () => void;
  isGuestMode?: boolean;
  guestEmail?: string;
}

const PaidState: React.FC<PaidStateProps> = ({ amount, onContinue, isGuestMode, guestEmail }) => (
  <div className={classes.paidOverlay}>
    <div className={classes.paidCard}>
      <div className={classes.paidGlow} />
      <ThemeIcon size={80} radius="xl" color="green" variant="light" className={classes.paidIcon}>
        <IconCircleCheckFilled size={48} />
      </ThemeIcon>
      <Text className={classes.paidTitle}>Pagamento Confirmado!</Text>
      <Text className={classes.paidAmount}>
        {new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(amount)}
      </Text>
      <Text c="dimmed" ta="center" size="sm" mb="xl">
        {isGuestMode ? (
          <>
            Sua inscrição está confirmada. O comprovante foi enviado para o seu e-mail.<br /><br />
            {guestEmail ? (
              <>
                <b>Importante:</b> Você precisa fazer login com a conta do e-mail <b>{guestEmail}</b> para visualizar seu ingresso no site.
              </>
            ) : (
              <>
                <b>Importante:</b> Você precisa fazer login com a conta do seu e-mail para visualizar seu ingresso no site.
              </>
            )}
          </>
        ) : (
          <>Sua inscrição está confirmada. Você já pode acessar seu ingresso em <b>Meus Ingressos</b>.</>
        )}
      </Text>
      <Button
        fullWidth
        size="md"
        color="green"
        variant="light"
        onClick={onContinue}
        leftSection={<IconCheck size={18} />}
      >
        {isGuestMode ? 'Ir para a Página Inicial' : 'Ver Meus Ingressos'}
      </Button>
    </div>
  </div>
);

// ─── Main PIX Page ─────────────────────────────────────────────────────────────
const PixContent: React.FC<{ billingId: string; isGuestMode?: boolean }> = ({
  billingId,
  isGuestMode = false,
}) => {
  const navigate = useNavigate();

  const guestEmail = React.useMemo(() => {
    if (!isGuestMode) return undefined;
    return sessionStorage.getItem('guestCheckoutEmail') || undefined;
  }, [isGuestMode]);

  const { data: billing, isLoading: loadingBilling, isError: errorBilling } = useBillingStatus(billingId, isGuestMode);
  const { data: pixData, isLoading: loadingPix, isError: errorPix } = usePixData(
    billingId,
    !!billing && billing.status === 'PENDING' && !errorBilling,
    isGuestMode
  );

  const isPaid = billing?.status === 'PAID';
  const isFailed = billing?.status === 'FAILED' || billing?.status === 'CANCELED';

  const [fallbackExpiration] = React.useState(
    () => new Date(Date.now() + 3600_000).toISOString()
  );
  const countdown = useCountdown(pixData?.expirationDate ?? fallbackExpiration);

  const formatAmount = (v: number) =>
    new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(v);

  if (isPaid && billing) {
    return (
      <PaidState
        amount={billing.amount}
        isGuestMode={isGuestMode}
        guestEmail={guestEmail}
        onContinue={() => navigate({ to: isGuestMode ? '/' : '/perfil/meus-ingressos' })}
      />
    );
  }

  return (
    <div className={classes.wrapper}>
      {/* Animated background orbs */}
      <div className={classes.orb1} />
      <div className={classes.orb2} />

      <Container size={520} className={classes.container}>
        {/* Back */}
        <Button
          variant="subtle"
          leftSection={<IconArrowLeft size={16} />}
          mb="lg"
          onClick={() => navigate({ to: isGuestMode ? '/' : '/perfil/meus-ingressos' })}
          className={classes.backBtn}
        >
          {isGuestMode ? 'Voltar para o início' : 'Meus Ingressos'}
        </Button>

        <div className={classes.card}>
          {/* Card shine */}
          <div className={classes.cardShine} />

          {/* Header */}
          <div className={classes.cardHeader}>
            <Group justify="space-between" align="center">
              <div>
                <Text className={classes.headerLabel}>PAGAMENTO VIA</Text>
                <Text className={classes.headerTitle}>PIX</Text>
              </div>
              <Badge
                variant="dot"
                color={isFailed ? 'red' : 'yellow'}
                size="lg"
                className={classes.statusBadge}
              >
                {isFailed ? 'Falhou' : 'Aguardando'}
              </Badge>
            </Group>
            {billing && (
              <Text className={classes.amountDisplay}>
                {formatAmount(billing.amount)}
              </Text>
            )}
          </div>

          {/* Body */}
          <div className={classes.cardBody}>
            {errorBilling || (!loadingBilling && !billing) ? (
              <div className={classes.errorState}>
                <IconAlertCircleFilled size={48} style={{ color: 'var(--mantine-color-red-5)' }} />
                <Text fw={600} c="white" mt="md">Erro ao carregar cobrança</Text>
                <Text c="dimmed" size="sm" ta="center">
                  Esta cobrança pode ter expirado, sido cancelada ou não foi encontrada.
                </Text>
                <Button variant="light" color="red" mt="lg" onClick={() => navigate({ to: '/eventos' })}>
                  Ver Eventos
                </Button>
              </div>
            ) : (loadingBilling && !billing) ? (
              <div className={classes.loadingState}>
                <Loader size="xl" color="vibe-purple" type="dots" />
                <Text c="dimmed" mt="md">Carregando dados da cobrança…</Text>
              </div>
            ) : isFailed ? (
              <div className={classes.errorState}>
                <IconAlertCircleFilled size={48} style={{ color: 'var(--mantine-color-red-5)' }} />
                <Text fw={600} c="white" mt="md">Cobrança expirada ou cancelada</Text>
                <Text c="dimmed" size="sm" ta="center">
                  Volte para a página do evento e tente se inscrever novamente.
                </Text>
                <Button variant="light" color="red" mt="lg" onClick={() => navigate({ to: '/eventos' })}>
                  Ver Eventos
                </Button>
              </div>
            ) : loadingPix ? (
              <div className={classes.loadingState}>
                <Loader size="xl" color="vibe-purple" type="dots" />
                <Text c="dimmed" mt="md">Gerando QR Code…</Text>
              </div>
            ) : errorPix ? (
              <div className={classes.errorState}>
                <IconAlertCircleFilled size={48} style={{ color: 'var(--mantine-color-red-5)' }} />
                <Text fw={600} c="white" mt="md">Erro ao gerar o PIX</Text>
                <Text c="dimmed" size="sm" ta="center">
                  Tente atualizar a página ou aguarde alguns minutos.
                </Text>
              </div>
            ) : pixData ? (
              <>
                {/* QR Code */}
                <div className={classes.qrWrapper}>
                  <img
                    src={`data:image/png;base64,${pixData.encodedImage}`}
                    alt="QR Code PIX"
                    className={classes.qrImage}
                  />
                  <div className={classes.qrCorner + ' ' + classes.qrTL} />
                  <div className={classes.qrCorner + ' ' + classes.qrTR} />
                  <div className={classes.qrCorner + ' ' + classes.qrBL} />
                  <div className={classes.qrCorner + ' ' + classes.qrBR} />
                </div>

                {/* Countdown */}
                {!countdown.expired ? (
                  <Group justify="center" gap="xs" mb="lg">
                    <IconClockHour4 size={16} style={{ color: 'var(--mantine-color-yellow-4)' }} />
                    <Text size="sm" c="yellow.4" fw={600}>
                      Expira em{' '}
                      {countdown.days > 0 && `${countdown.days}d `}
                      {countdown.hours > 0 && `${String(countdown.hours).padStart(2, '0')}:`}
                      {String(countdown.minutes).padStart(2, '0')}:{String(countdown.seconds).padStart(2, '0')}
                    </Text>
                  </Group>
                ) : (
                  <Group justify="center" mb="lg">
                    <Badge color="red" variant="light">QR Code expirado — recarregue a página</Badge>
                  </Group>
                )}

                <Text size="xs" c="dimmed" ta="center" mb="sm" tt="uppercase" fw={600} style={{ letterSpacing: 1 }}>
                  Pix Copia e Cola
                </Text>

                {/* Copy paste code */}
                <div className={classes.copyBlock}>
                  <Text className={classes.copyCode} lineClamp={2}>
                    {pixData.payload}
                  </Text>
                  <CopyButton value={pixData.payload} timeout={2500}>
                    {({ copied, copy }) => (
                      <Tooltip label={copied ? 'Copiado!' : 'Copiar'} position="top">
                        <ActionIcon
                          size="xl"
                          variant="light"
                          color={copied ? 'green' : 'vibe-purple'}
                          onClick={copy}
                          className={classes.copyBtn}
                        >
                          {copied ? <IconCheck size={20} /> : <IconCopy size={20} />}
                        </ActionIcon>
                      </Tooltip>
                    )}
                  </CopyButton>
                </div>

                {/* Instructions */}
                <ol className={classes.steps}>
                  <li>Abra o app do seu banco</li>
                  <li>Escaneie o QR Code <b>ou</b> cole o código acima</li>
                  <li>Confirme o pagamento de {billing && formatAmount(billing.amount)}</li>
                  <li>Esta página atualiza automaticamente ✨</li>
                </ol>

                <Group justify="center" mt="sm" gap="xs">
                  <Loader size="xs" color="dimmed" />
                  <Text size="xs" c="dimmed">Verificando pagamento automaticamente…</Text>
                </Group>
              </>
            ) : null}
          </div>
        </div>

        {/* Security note */}
        <Group justify="center" mt="lg" gap="xs">
          <IconQrcode size={14} style={{ color: 'var(--mantine-color-dimmed)' }} />
          <Text size="xs" c="dimmed">Pagamento 100% seguro via PIX — Banco Central do Brasil</Text>
        </Group>
      </Container>
    </div>
  );
};

export const PixPaymentPage: React.FC<{
  billingId: string;
  isGuestMode?: boolean;
}> = ({ billingId, isGuestMode }) => (
  <Suspense
    fallback={
      <div style={{ display: 'flex', height: '100vh', alignItems: 'center', justifyContent: 'center' }}>
        <Loader size="xl" color="vibe-purple" />
      </div>
    }
  >
    <PixContent billingId={billingId} isGuestMode={isGuestMode} />
  </Suspense>
);
