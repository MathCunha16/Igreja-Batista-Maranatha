import React, { useCallback, useState } from 'react';
import {
  TextInput,
  PasswordInput,
  Button,
  Text,
  Stack,
  Alert,
  Divider,
  Group,
  ThemeIcon,
  Badge,
} from '@mantine/core';
import { useForm } from '@mantine/form';
import {
  IconArrowLeft,
  IconArrowRight,
  IconCheck,
  IconCurrencyReal,
  IconLock,
  IconMail,
  IconShield,
  IconTicket,
  IconAlertCircle,
} from '@tabler/icons-react';
import { Link, useNavigate } from '@tanstack/react-router';
import {
  useCreateGuestRegistration,
  useCreateRegistration,
  autoLoginAfterGuest,
} from '../hooks/useRegistrations';
import { formatCpf, formatPhone, digitsOnly } from '@/utils/masks';
import type { CreateGuestRegistrationRequest, CreateRegistrationRequest } from '../types';
import classes from './GuestCheckoutPage.module.css';

/* ── Types ─────────────────────────────────────────────────── */
interface TicketSummary {
  id: string;
  title: string;
  price: number;
  requiresAccessCode: boolean;
}

export interface GuestCheckoutPageProps {
  eventId: string;
  eventSlug: string;
  ticket: TicketSummary;
  /**
   * 'guest'              → Unlogged visitor: shows step 1 (name/email/password) + step 2 (CPF/phone).
   * 'incomplete-profile' → Logged in user with incomplete profile: skips directly to step 2 (CPF/phone).
   *                        Uses the authenticated endpoint (not the guest endpoint).
   */
  mode: 'guest' | 'incomplete-profile';
  /** Pre-filled name for logged in users with incomplete profiles */
  prefillName?: string;
}

/* ── Helpers ────────────────────────────────────────────────── */
const formatCurrency = (v: number) =>
  new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(v);

type Step = 1 | 2;

/* ── Step indicator ─────────────────────────────────────────── */
/**
 * For the 'incomplete-profile' mode, step 1 is skipped — so we show
 * just a simple indication of "Single step" to avoid confusion.
 */
const StepIndicator: React.FC<{ current: Step; showBothSteps: boolean }> = ({
  current,
  showBothSteps,
}) => {
  if (!showBothSteps) {
    return (
      <div className={classes.stepBar}>
        <div className={classes.stepDot}>
          <div className={classes.stepCircle} data-active={true}>
            1
          </div>
          <span className={classes.stepLabel} data-active={true}>
            Complete seu perfil
          </span>
        </div>
      </div>
    );
  }

  const steps = [
    { label: 'Seus dados', n: 1 as Step },
    { label: 'Pagamento', n: 2 as Step },
  ];

  return (
    <div className={classes.stepBar}>
      {steps.map((s, i) => {
        const isDone = current > s.n;
        const isActive = current === s.n;
        const isInactive = !isDone && !isActive;

        return (
          <React.Fragment key={s.n}>
            {i > 0 && <div className={classes.stepConnector} />}
            <div className={classes.stepDot}>
              <div
                className={classes.stepCircle}
                data-active={isActive || undefined}
                data-done={isDone || undefined}
                data-inactive={isInactive || undefined}
              >
                {isDone ? <IconCheck size={14} /> : s.n}
              </div>
              <span
                className={classes.stepLabel}
                data-active={isActive || undefined}
                data-inactive={isInactive || undefined}
              >
                {s.label}
              </span>
            </div>
          </React.Fragment>
        );
      })}
    </div>
  );
};

/* ── Success screen ─────────────────────────────────────────── */
interface SuccessScreenProps {
  ticketTitle: string;
  isPaid: boolean;
  isGuest: boolean;
  eventSlug: string;
}

const SuccessScreen: React.FC<SuccessScreenProps> = ({
  ticketTitle,
  isPaid,
  isGuest,
  eventSlug,
}) => (
  <div className={classes.successWrapper}>
    <div className={classes.successIcon}>
      <IconCheck size={36} color="#fff" strokeWidth={2.5} />
    </div>

    <h1 className={classes.successTitle}>
      {isPaid ? 'Inscrição realizada!' : 'Inscrição confirmada!'}
    </h1>

    <p className={classes.successSubtitle}>
      {isPaid
        ? 'Sua inscrição foi registrada. Em instantes você será redirecionado para a tela de pagamento PIX.'
        : `Você garantiu sua vaga para "${ticketTitle}". O comprovante foi enviado para o seu e-mail.`}
    </p>

    {!isPaid && (
      <>
        <Divider className={classes.successDivider} />

        <div className={classes.emailBadge}>
          <IconMail size={16} />
          <span>Verifique seu e-mail — o ingresso está lá!</span>
        </div>

        <Text size="sm" c="dimmed" mb="xl" style={{ lineHeight: 1.6 }}>
          {isGuest
            ? 'Sua conta foi criada! Faça login com o e-mail e senha que você cadastrou para acessar "Meus Ingressos".'
            : 'Acesse "Meus Ingressos" no seu perfil para visualizar e usar seu ingresso.'}
        </Text>

        <Group gap="sm" justify="center" wrap="wrap">
          <a href={`/eventos/${eventSlug}`} style={{ textDecoration: 'none' }}>
            <Button variant="subtle" color="gray" leftSection={<IconArrowLeft size={16} />}>
              Voltar ao evento
            </Button>
          </a>

          {isGuest ? (
            <Button component={Link} to="/login" color="vibe-purple" variant="filled">
              Fazer login
            </Button>
          ) : (
            <Button component={Link} to="/perfil" color="vibe-purple" variant="filled">
              Ver meus ingressos
            </Button>
          )}
        </Group>
      </>
    )}
  </div>
);

/* ── Main component ─────────────────────────────────────────── */
export const GuestCheckoutPage: React.FC<GuestCheckoutPageProps> = ({
  eventId,
  eventSlug,
  ticket,
  mode,
  prefillName,
}) => {
  const navigate = useNavigate();
  const isPaid = ticket.price > 0;
  const isGuest = mode === 'guest';
  const showBothSteps = isGuest;

  // Derived: which step to start on
  const initialStep: Step = isGuest ? 1 : 2;
  const [step, setStep] = useState<Step>(initialStep);
  const [succeeded, setSucceeded] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);

  const guestMutation = useCreateGuestRegistration();
  const authMutation = useCreateRegistration();

  const isSubmitting = guestMutation.isPending || authMutation.isPending;

  // ── Step 1 form — only used in guest mode ──────────────────
  const step1Form = useForm({
    initialValues: {
      fullName: '',
      email: '',
      confirmEmail: '',
      password: '',
    },
    validate: {
      fullName: (v) =>
        v.trim().length < 3 ? 'Nome deve ter pelo menos 3 caracteres' : null,
      email: (v) =>
        /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v.trim()) ? null : 'E-mail inválido',
      confirmEmail: (v, values) =>
        v.trim() !== values.email.trim() ? 'Os e-mails informados não coincidem' : null,
      password: (v) =>
        v.length < 6 ? 'A senha deve ter pelo menos 6 caracteres' : null,
    },
  });

  // ── Step 2 form — used by both modes ──────────────────────
  const step2Form = useForm({
    initialValues: {
      cpf: '',
      phone: '',
      accessCode: '',
    },
    validate: {
      cpf: (v) =>
        digitsOnly(v).length !== 11 ? 'CPF inválido (11 dígitos)' : null,
      phone: (v) =>
        digitsOnly(v).length !== 11 ? 'Telefone inválido (11 dígitos com DDD)' : null,
      accessCode: (v) =>
        ticket.requiresAccessCode && !v.trim()
          ? 'Código de acesso obrigatório'
          : null,
    },
  });

  const handleStep1Next = useCallback(() => {
    setStep(2);
  }, []);

  const handleSubmit = useCallback(
    async (paymentValues: { cpf: string; phone: string; accessCode: string }) => {
      setSubmitError(null);

      try {
        if (isGuest) {
          // ── Guest flow: create account + registration in one call ──
          const guestPayload: CreateGuestRegistrationRequest = {
            ticketId: ticket.id,
            fullName: step1Form.values.fullName.trim(),
            email: step1Form.values.email.trim(),
            password: step1Form.values.password,
            cpf: digitsOnly(paymentValues.cpf),
            phone: digitsOnly(paymentValues.phone),
            ...(ticket.requiresAccessCode
              ? { accessCode: paymentValues.accessCode.trim() }
              : {}),
            ...(isPaid ? { billingMethod: 'PIX' as const } : {}),
          };

          const registration = await guestMutation.mutateAsync({
            eventId,
            request: guestPayload,
          });

          if (isPaid && registration.billingId) {
            try {
              // Auto-login so the PIX page can fetch billing data
              await autoLoginAfterGuest(
                step1Form.values.email.trim(),
                step1Form.values.password
              );
              navigate({
                to: '/pagamento/$billingId',
                params: { billingId: registration.billingId },
              } as never);
            } catch {
              // Auto-login failed (e.g. wrong password for existing email)
              // Store email in sessionStorage to prevent PII leak in URL query params
              sessionStorage.setItem('guestCheckoutEmail', step1Form.values.email.trim());
              // Redirect to payment page as guest
              navigate({
                to: '/pagamento/$billingId',
                params: { billingId: registration.billingId },
                search: {
                  guest: 'true',
                },
              } as never);
            }
          } else {
            setSucceeded(true);
          }
        } else {
          // ── Incomplete-profile flow: user is authenticated, use regular endpoint ──
          const authPayload: CreateRegistrationRequest = {
            ticketId: ticket.id,
            cpf: digitsOnly(paymentValues.cpf),
            phone: digitsOnly(paymentValues.phone),
            ...(ticket.requiresAccessCode
              ? { accessCode: paymentValues.accessCode.trim() }
              : {}),
            ...(isPaid ? { billingMethod: 'PIX' as const } : {}),
          };

          const registration = await authMutation.mutateAsync({
            eventId,
            request: authPayload,
          });

          if (isPaid && registration.billingId) {
            navigate({
              to: '/pagamento/$billingId',
              params: { billingId: registration.billingId },
            } as never);
          } else {
            setSucceeded(true);
          }
        }
      } catch (err: unknown) {
        const e = err as { payload?: { message?: string }; message?: string };
        const msg =
          e?.payload?.message ||
          e?.message ||
          'Não foi possível completar sua inscrição. Tente novamente.';
        setSubmitError(msg);
      }
    },
    [
      isGuest,
      isPaid,
      ticket,
      eventId,
      step1Form.values,
      guestMutation,
      authMutation,
      navigate,
    ]
  );

  /* ── Success screen ── */
  if (succeeded) {
    return (
      <div className={classes.wrapper}>
        <SuccessScreen
          ticketTitle={ticket.title}
          isPaid={false}
          isGuest={isGuest}
          eventSlug={eventSlug}
        />
      </div>
    );
  }

  return (
    <div className={classes.wrapper}>
      {/* ── Hero ── */}
      <div className={classes.hero}>
        <div className={classes.heroInner}>
          <a href={`/eventos/${eventSlug}`} className={classes.backLink}>
            <IconArrowLeft size={14} />
            Voltar ao evento
          </a>

          <h1 className={classes.heroTitle}>Garantir Ingresso</h1>
          <p className={classes.heroSubtitle}>
            {isGuest ? 'Compra segura e rápida' : 'Complete seu perfil para garantir sua vaga'}
          </p>

          <StepIndicator current={step} showBothSteps={showBothSteps} />
        </div>
      </div>

      {/* ── Content ── */}
      <div className={classes.content}>
        {/* Ticket summary */}
        <div className={classes.summaryCard}>
          <Group justify="space-between" align="center">
            <Group gap="sm">
              <ThemeIcon size={36} radius="md" color="vibe-purple" variant="light">
                <IconTicket size={20} />
              </ThemeIcon>
              <div>
                <Text className={classes.summaryTicketName}>{ticket.title}</Text>
                {isPaid && (
                  <Text size="xs" c="dimmed">
                    Pagamento via PIX
                  </Text>
                )}
              </div>
            </Group>
            <div style={{ textAlign: 'right' }}>
              {isPaid ? (
                <span className={classes.summaryPrice}>{formatCurrency(ticket.price)}</span>
              ) : (
                <span className={classes.summaryFree}>Gratuito</span>
              )}
            </div>
          </Group>
        </div>

        {/* ── Step 1 — Account info (guest only) ── */}
        {isGuest && step === 1 && (
          <div className={classes.formCard}>
            <p className={classes.formTitle}>Crie sua conta</p>

            <form onSubmit={step1Form.onSubmit(handleStep1Next)}>
              <Stack gap="md">
                <TextInput
                  label="Nome completo"
                  placeholder="João da Silva"
                  withAsterisk
                  autoComplete="name"
                  {...step1Form.getInputProps('fullName')}
                  onChange={(event) => {
                    const cleanValue = event.currentTarget.value.replace(/[^A-Za-zÀ-ÿ\s'-]/g, "");
                    step1Form.setFieldValue('fullName', cleanValue);
                  }}
                />

                <TextInput
                  label="E-mail"
                  placeholder="joao@email.com"
                  withAsterisk
                  type="email"
                  autoComplete="email"
                  {...step1Form.getInputProps('email')}
                />

                <TextInput
                  label="Confirmar e-mail"
                  placeholder="joao@email.com"
                  withAsterisk
                  type="email"
                  autoComplete="email"
                  {...step1Form.getInputProps('confirmEmail')}
                />

                <PasswordInput
                  label="Crie uma senha"
                  placeholder="Mínimo 6 caracteres"
                  withAsterisk
                  autoComplete="new-password"
                  {...step1Form.getInputProps('password')}
                />
                <p className={classes.passwordHint}>
                  🔐 Após a conclusão da compra, esta senha será usada para acessar sua
                  conta e visualizar seus ingressos.
                </p>

                <Button
                  type="submit"
                  color="vibe-purple"
                  fullWidth
                  rightSection={<IconArrowRight size={16} />}
                >
                  Continuar para pagamento
                </Button>
              </Stack>
            </form>
          </div>
        )}

        {/* ── Step 2 — Payment / Profile completion ── */}
        {step === 2 && (
          <div className={classes.formCard}>
            <p className={classes.formTitle}>
              {isGuest ? 'Dados de pagamento' : 'Complete seu cadastro para prosseguir'}
            </p>

            {/* For incomplete-profile users: explain why we need these */}
            {!isGuest && (
              <Alert
                icon={<IconAlertCircle size={18} />}
                color="blue"
                variant="light"
                mb="md"
              >
                {prefillName && (
                  <Text fw={600} size="sm" mb={4}>
                    Olá, {prefillName}!
                  </Text>
                )}
                Para emitir seu ingresso, precisamos do seu CPF e telefone.
                Eles serão salvos no seu perfil automaticamente.
              </Alert>
            )}

            <form onSubmit={step2Form.onSubmit(handleSubmit)}>
              <Stack gap="md">
                {/* PIX method badge (only shown for paid tickets) */}
                {isPaid && (
                  <div className={classes.pixBadge}>
                    <ThemeIcon size={32} radius="md" color="green" variant="light">
                      <IconCurrencyReal size={18} />
                    </ThemeIcon>
                    <div>
                      <Text fw={600} size="sm" c="white">
                        PIX
                      </Text>
                      <Text className={classes.pixBadgeText}>
                        Pague de forma instantânea e segura
                      </Text>
                    </div>
                    <Badge color="green" variant="light" ml="auto">
                      Selecionado
                    </Badge>
                  </div>
                )}

                <TextInput
                  label="CPF"
                  placeholder="000.000.000-00"
                  withAsterisk
                  value={step2Form.values.cpf}
                  error={step2Form.errors.cpf}
                  onChange={(e) => {
                    step2Form.setFieldValue('cpf', formatCpf(e.currentTarget.value));
                  }}
                />

                <TextInput
                  label="Telefone (com DDD)"
                  placeholder="(00) 00000-0000"
                  withAsterisk
                  value={step2Form.values.phone}
                  error={step2Form.errors.phone}
                  onChange={(e) => {
                    step2Form.setFieldValue('phone', formatPhone(e.currentTarget.value));
                  }}
                />

                {ticket.requiresAccessCode && (
                  <TextInput
                    label="Código de Acesso"
                    placeholder="Ex: MEMBRO100"
                    description="Este lote é restrito. Informe o código para prosseguir."
                    withAsterisk
                    leftSection={<IconLock size={16} />}
                    {...step2Form.getInputProps('accessCode')}
                  />
                )}

                {submitError && (
                  <Alert
                    icon={<IconAlertCircle size={18} />}
                    color="red"
                    variant="light"
                    title="Erro na inscrição"
                    onClose={() => setSubmitError(null)}
                    withCloseButton
                  >
                    {submitError}
                  </Alert>
                )}

                <Divider />

                <div className={classes.actions}>
                  {/* Back button only shown in guest mode on step 2 */}
                  {isGuest && (
                    <Button
                      variant="subtle"
                      color="gray"
                      onClick={() => setStep(1)}
                      leftSection={<IconArrowLeft size={16} />}
                      disabled={isSubmitting}
                    >
                      Voltar
                    </Button>
                  )}
                  <Button
                    type="submit"
                    color="vibe-purple"
                    loading={isSubmitting}
                    fullWidth={!isGuest}
                    rightSection={!isSubmitting ? <IconCheck size={16} /> : null}
                  >
                    {isPaid ? 'Confirmar e Gerar PIX' : 'Confirmar Inscrição'}
                  </Button>
                </div>
              </Stack>
            </form>
          </div>
        )}

        <div className={classes.securityNote}>
          <IconShield size={13} />
          <span>Seus dados são protegidos e nunca serão compartilhados.</span>
        </div>
      </div>
    </div>
  );
};

export default GuestCheckoutPage;
