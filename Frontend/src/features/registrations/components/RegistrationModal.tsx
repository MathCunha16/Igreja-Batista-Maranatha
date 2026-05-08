import React from 'react';
import {
  Modal, TextInput, Text, Group, Button, Alert, Stack, Divider, ActionIcon, ScrollArea
} from '@mantine/core';
import { useForm } from '@mantine/form';
import { IconAlertCircle, IconX } from '@tabler/icons-react';
import { useNavigate } from '@tanstack/react-router';
import { useCreateRegistration } from '../hooks/useRegistrations';
import type { EventTicketViewResponse } from '@/features/events/types';
import type { CreateRegistrationRequest } from '../types';
import { notifications } from '@mantine/notifications';
import { formatCpf, formatPhone, digitsOnly } from '@/utils/masks';
import classes from './RegistrationModal.module.css';

interface RegistrationModalProps {
  opened: boolean;
  onClose: () => void;
  onSuccess: () => void;
  eventId: string;
  ticket: EventTicketViewResponse | null;
  isProfileComplete: boolean;
}

export const RegistrationModal: React.FC<RegistrationModalProps> = ({
  opened,
  onClose,
  onSuccess,
  eventId,
  ticket,
  isProfileComplete,
}) => {
  const navigate = useNavigate();
  const createMutation = useCreateRegistration();
  const isPaid = !!ticket && ticket.price > 0;

  const form = useForm({
    initialValues: {
      accessCode: '',
      cpf: '',
      phone: '',
    },
    validate: {
      accessCode: (v) =>
        ticket?.requiresAccessCode && !v ? 'Código de acesso obrigatório' : null,
      cpf: (v) =>
        !isProfileComplete && digitsOnly(v).length !== 11
          ? 'CPF inválido (11 dígitos)'
          : null,
      phone: (v) =>
        !isProfileComplete && digitsOnly(v).length !== 11
          ? 'Telefone inválido (11 dígitos)'
          : null,
    },
  });

  const handleClose = () => {
    form.reset();
    onClose();
  };

  const handleSubmit = (values: typeof form.values) => {
    if (!ticket) return;

    const payload: CreateRegistrationRequest = {
      ticketId: ticket.id,
      ...(ticket.requiresAccessCode ? { accessCode: values.accessCode } : {}),
      ...(!isProfileComplete
        ? {
            cpf: digitsOnly(values.cpf),
            phone: digitsOnly(values.phone),
          }
        : {}),
      ...(isPaid ? { billingMethod: 'PIX' as const } : {}),
    };

    createMutation.mutate(
      { eventId, request: payload },
      {
        onSuccess: (registration) => {
          form.reset();
          onSuccess();
          onClose();
          // For paid registrations, redirect directly to the PIX payment page
          if (isPaid && registration.billingId) {
            navigate({ to: '/pagamento/$billingId' as string, params: { billingId: registration.billingId } as never });
          } else {
            notifications.show({
              title: '🎉 Inscrição confirmada!',
              message: 'Sua vaga está garantida! Acompanhe em "Meus Ingressos".',
              color: 'green',
            });
          }
        },
        onError: (err: unknown) => {
          const e = err as { payload?: { message?: string } };
          notifications.show({
            title: 'Erro na inscrição',
            message: e.payload?.message || 'Não foi possível completar sua inscrição. Tente novamente.',
            color: 'red',
          });
        },
      }
    );
  };

  if (!ticket) return null;

  return (
    <Modal
      opened={opened}
      onClose={handleClose}
      title={null}
      centered
      size="md"
      scrollAreaComponent={ScrollArea.Autosize}
      classNames={{ content: classes.modalContent, header: classes.modalHeader }}
    >
      <div className={classes.header}>
        <ActionIcon
          variant="subtle"
          color="gray"
          onClick={handleClose}
          className={classes.closeBtn}
          aria-label="Fechar"
        >
          <IconX size={18} />
        </ActionIcon>
        <Text className={classes.eventLabel}>INSCRIÇÃO</Text>
        <Text className={classes.ticketName}>{ticket.title}</Text>
        <Text className={classes.price}>
          {ticket.price === 0
            ? 'Gratuito'
            : new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(ticket.price)}
        </Text>
        {isPaid && (
          <Text size="xs" c="dimmed" mt={4}>Pagamento via PIX — gerado após confirmação</Text>
        )}
      </div>

      <Divider my="md" />

      <form onSubmit={form.onSubmit(handleSubmit)} style={{ padding: '0 1rem 1rem' }}>
        <Stack gap="md">
          {/* Incomplete profile — collect CPF + Phone inline */}
          {!isProfileComplete && (
            <>
              <Alert
                icon={<IconAlertCircle size={18} />}
                color="yellow"
                variant="light"
                title="Complete seu perfil"
              >
                Para emitir um ingresso válido, precisamos do seu CPF e telefone.
                Eles serão salvos no seu perfil automaticamente.
              </Alert>

              <TextInput
                label="CPF"
                placeholder="000.000.000-00"
                withAsterisk
                value={form.values.cpf}
                error={form.errors.cpf}
                onChange={(e) => {
                  form.setFieldValue('cpf', formatCpf(e.currentTarget.value));
                }}
              />

              <TextInput
                label="Telefone"
                placeholder="(00) 00000-0000"
                withAsterisk
                value={form.values.phone}
                error={form.errors.phone}
                onChange={(e) => {
                  form.setFieldValue('phone', formatPhone(e.currentTarget.value));
                }}
              />

              <Divider />
            </>
          )}

          {/* Restricted access code */}
          {ticket.requiresAccessCode && (
            <TextInput
              label="Código de Acesso"
              placeholder="Ex: MEMBRO100"
              description="Este lote é restrito. Informe o código para prosseguir."
              withAsterisk
              {...form.getInputProps('accessCode')}
            />
          )}

          {/* PIX info */}
          {isPaid && (
            <Alert color="blue" variant="light" icon={<IconAlertCircle size={18} />}>
              Após confirmar, um PIX será gerado. Acompanhe o pagamento em <b>Meus Ingressos</b>.
            </Alert>
          )}

          <Group justify="flex-end" mt="xs">
            <Button variant="subtle" onClick={handleClose}>Cancelar</Button>
            <Button
              type="submit"
              loading={createMutation.isPending}
              color="vibe-purple"
            >
              {isPaid ? 'Confirmar e Gerar PIX' : 'Confirmar Inscrição'}
            </Button>
          </Group>
        </Stack>
      </form>
    </Modal>
  );
};
