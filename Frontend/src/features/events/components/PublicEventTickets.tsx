import React, { Suspense, useState } from 'react';
import { Title, Card, Text, Group, Badge, Button, ThemeIcon, Box, Modal, Skeleton, Image, Alert } from '@mantine/core';
import { IconTicket, IconCheck, IconLock, IconAlertCircle } from '@tabler/icons-react';
import { useTickets } from '../hooks/useTickets';
import { useUserProfile } from '@/features/users/hooks/useUserProfile';
import { useAuthStore } from '@/store/useAuthStore';
import { RegistrationModal } from '@/features/registrations/components/RegistrationModal';
import type { EventTicketViewResponse } from '../types';
import { useQueryClient } from '@tanstack/react-query';
import { userKeys } from '@/features/users/hooks/useUserProfile';
import classes from './PublicEventTickets.module.css';

// Inner component that needs auth context
const TicketList: React.FC<{ eventId: string }> = ({ eventId }) => {
  const { data: ticketsData } = useTickets(eventId);
  const { data: user } = useUserProfile();
  const queryClient = useQueryClient();
  const [selectedTicket, setSelectedTicket] = useState<EventTicketViewResponse | null>(null);

  const activeTickets = ticketsData.content.filter(ticket => ticket.active);

  if (activeTickets.length === 0) return null;

  return (
    <Box mt={40} className={classes.wrapper}>
      <Title order={3} className={classes.sectionTitle} mb="xl">
        Ingressos Disponíveis
      </Title>

      <div className={classes.grid}>
        {activeTickets.map(ticket => {
          const isSoldOut = ticket.quantityTotal !== null &&
            ticket.quantityTotal !== undefined &&
            ticket.quantitySold >= ticket.quantityTotal;

          return (
            <Card
              key={ticket.id}
              className={`${classes.ticketCard} ${isSoldOut ? classes.soldOut : ''}`}
            >
              <div className={classes.ticketHeader}>
                <Group justify="space-between" align="flex-start" wrap="nowrap">
                  <div>
                    <Text className={classes.ticketTitle}>{ticket.title}</Text>
                    {ticket.requiresAccessCode && (
                      <Badge
                        color="violet"
                        variant="light"
                        size="xs"
                        leftSection={<IconLock size={10} />}
                        mt={4}
                      >
                        Acesso Restrito
                      </Badge>
                    )}
                  </div>
                  <ThemeIcon
                    size={40}
                    radius="md"
                    variant="light"
                    color={isSoldOut ? 'gray' : 'vibe-purple'}
                    className={classes.ticketIcon}
                  >
                    <IconTicket size={24} />
                  </ThemeIcon>
                </Group>
              </div>

              <div className={classes.ticketBody}>
                {ticket.description && (
                  <Text size="sm" c="dimmed" mb="md" lineClamp={3}>
                    {ticket.description}
                  </Text>
                )}
                <ul className={classes.featuresList}>
                  <li>
                    <IconCheck size={16} className={classes.checkIcon} />
                    <span>Acesso ao evento</span>
                  </li>
                  {ticket.price > 0 && (
                    <li>
                      <IconCheck size={16} className={classes.checkIcon} />
                      <span>Compra segura via PIX</span>
                    </li>
                  )}
                </ul>
              </div>

              <div className={classes.ticketFooter}>
                <div className={classes.priceContainer}>
                  <Text className={classes.priceLabel}>Valor</Text>
                  <Text className={classes.priceValue}>
                    {ticket.price === 0
                      ? 'Gratuito'
                      : new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(ticket.price)}
                  </Text>
                </div>

                <Button
                  className={classes.buyButton}
                  variant={isSoldOut ? 'light' : 'filled'}
                  color={isSoldOut ? 'gray' : 'vibe-purple'}
                  disabled={isSoldOut}
                  fullWidth
                  onClick={() => setSelectedTicket(ticket)}
                >
                  {isSoldOut ? 'Esgotado' : 'Garantir Vaga'}
                </Button>
              </div>
            </Card>
          );
        })}
      </div>

      <RegistrationModal
        opened={!!selectedTicket}
        onClose={() => setSelectedTicket(null)}
        onSuccess={() => queryClient.invalidateQueries({ queryKey: userKeys.me() })}
        eventId={eventId}
        ticket={selectedTicket}
        isProfileComplete={!!user?.isProfileComplete}
      />
    </Box>
  );
};

// Wrapper that guards auth state
export const PublicEventTickets: React.FC<{ eventId: string }> = ({ eventId }) => {
  const accessToken = useAuthStore(s => s.accessToken);

  if (!accessToken) {
    return (
      <Box mt={40}>
        <Alert icon={<IconAlertCircle size={18} />} color="blue" variant="light">
          <Text fw={500}>Faça login para ver e garantir ingressos para este evento.</Text>
        </Alert>
      </Box>
    );
  }

  return (
    <Suspense fallback={<Skeleton height={200} mt={40} radius="md" />}>
      <TicketList eventId={eventId} />
    </Suspense>
  );
};
