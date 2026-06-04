import React, { Suspense, useCallback, useState } from 'react';
import {
  Title,
  Card,
  Text,
  Group,
  Badge,
  Button,
  ThemeIcon,
  Box,
  Skeleton,
} from '@mantine/core';
import { IconTicket, IconCheck, IconLock } from '@tabler/icons-react';
import { useNavigate } from '@tanstack/react-router';
import { useTickets } from '../hooks/useTickets';
import { useUserProfile } from '@/features/users/hooks/useUserProfile';
import { useAuthStore } from '@/store/useAuthStore';
import { RegistrationModal } from '@/features/registrations/components/RegistrationModal';
import type { EventTicketViewResponse } from '../types';
import { useQueryClient } from '@tanstack/react-query';
import { userKeys } from '@/features/users/hooks/useUserProfile';
import classes from './PublicEventTickets.module.css';

/* ─────────────────────────────────────────────────────────────
   Inner list component (rendered inside Suspense — has auth)
   ───────────────────────────────────────────────────────────── */
const AuthenticatedTicketList: React.FC<{ eventId: string; eventSlug: string }> = ({ eventId, eventSlug }) => {
  const { data: ticketsData } = useTickets(eventId);
  const { data: user } = useUserProfile();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [selectedTicket, setSelectedTicket] = useState<EventTicketViewResponse | null>(null);

  const activeTickets = ticketsData.content.filter((t) => t.active);

  const handleBuy = useCallback(
    (ticket: EventTicketViewResponse) => {
      // Profile complete → open the classic modal
      if (user?.isProfileComplete) {
        setSelectedTicket(ticket);
        return;
      }

      // Profile incomplete (or no user data) → go to the checkout page
      navigate({
        to: '/ingresso/$eventId/$ticketId',
        params: { eventId, ticketId: ticket.id },
        search: {
          ticketTitle: ticket.title,
          ticketPrice: ticket.price,
          requiresAccessCode: ticket.requiresAccessCode,
          eventSlug,
        },
      } as never);
    },
    [user, eventId, navigate, eventSlug]
  );

  if (activeTickets.length === 0) return null;

  return (
    <TicketGrid
      eventId={eventId}
      activeTickets={activeTickets}
      onBuy={handleBuy}
      selectedTicket={selectedTicket}
      onCloseModal={() => setSelectedTicket(null)}
      onSuccessModal={() =>
        queryClient.invalidateQueries({ queryKey: userKeys.me() })
      }
      isProfileComplete={!!user?.isProfileComplete}
    />
  );
};

/* ─────────────────────────────────────────────────────────────
   Guest list component (no auth needed)
   ───────────────────────────────────────────────────────────── */
const GuestTicketList: React.FC<{ eventId: string; eventSlug: string }> = ({ eventId, eventSlug }) => {
  const { data: ticketsData } = useTickets(eventId);
  const navigate = useNavigate();

  const activeTickets = ticketsData.content.filter((t) => t.active);

  const handleBuy = useCallback(
    (ticket: EventTicketViewResponse) => {
      navigate({
        to: '/ingresso/$eventId/$ticketId',
        params: { eventId, ticketId: ticket.id },
        search: {
          ticketTitle: ticket.title,
          ticketPrice: ticket.price,
          requiresAccessCode: ticket.requiresAccessCode,
          eventSlug,
        },
      } as never);
    },
    [eventId, navigate, eventSlug]
  );

  if (activeTickets.length === 0) return null;

  return (
    <TicketGrid
      eventId={eventId}
      activeTickets={activeTickets}
      onBuy={handleBuy}
      selectedTicket={null}
      onCloseModal={() => {}}
      onSuccessModal={() => {}}
      isProfileComplete={false}
    />
  );
};

/* ─────────────────────────────────────────────────────────────
   Shared ticket grid (pure UI, no data fetching)
   ───────────────────────────────────────────────────────────── */
interface TicketGridProps {
  eventId: string;
  activeTickets: EventTicketViewResponse[];
  onBuy: (ticket: EventTicketViewResponse) => void;
  selectedTicket: EventTicketViewResponse | null;
  onCloseModal: () => void;
  onSuccessModal: () => void;
  isProfileComplete: boolean;
}

const TicketGrid: React.FC<TicketGridProps> = ({
  eventId,
  activeTickets,
  onBuy,
  selectedTicket,
  onCloseModal,
  onSuccessModal,
  isProfileComplete,
}) => (
  <Box mt={40} className={classes.wrapper}>
    <Title order={3} className={classes.sectionTitle} mb="xl">
      Ingressos Disponíveis
    </Title>

    <div className={classes.grid}>
      {activeTickets.map((ticket) => {
        const isSoldOut =
          ticket.quantityTotal !== null &&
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
                      Requer Código de Acesso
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
                    : new Intl.NumberFormat('pt-BR', {
                        style: 'currency',
                        currency: 'BRL',
                      }).format(ticket.price)}
                </Text>
              </div>

              <Button
                className={classes.buyButton}
                variant={isSoldOut ? 'light' : 'filled'}
                color={isSoldOut ? 'gray' : 'vibe-purple'}
                disabled={isSoldOut}
                fullWidth
                onClick={() => onBuy(ticket)}
              >
                {isSoldOut ? 'Esgotado' : 'Garantir Vaga'}
              </Button>
            </div>
          </Card>
        );
      })}
    </div>

    {/* Modal is only used for logged-in users with complete profiles */}
    {selectedTicket && (
      <RegistrationModal
        opened={!!selectedTicket}
        onClose={onCloseModal}
        onSuccess={onSuccessModal}
        eventId={eventId}
        ticket={selectedTicket}
        isProfileComplete={isProfileComplete}
      />
    )}
  </Box>
);

/* ─────────────────────────────────────────────────────────────
   Public wrapper — shows tickets to everyone (guest + logged-in)
   ───────────────────────────────────────────────────────────── */
export const PublicEventTickets: React.FC<{ eventId: string; eventSlug: string }> = ({ eventId, eventSlug }) => {
  const accessToken = useAuthStore((s) => s.accessToken);

  return (
    <Suspense fallback={<Skeleton height={200} mt={40} radius="md" />}>
      {accessToken ? (
        /* Logged-in: load user profile to decide between modal and checkout page */
        <AuthenticatedTicketList eventId={eventId} eventSlug={eventSlug} />
      ) : (
        /* Guest: still show tickets — clicking navigates to checkout page */
        <GuestTicketList eventId={eventId} eventSlug={eventSlug} />
      )}
    </Suspense>
  );
};
