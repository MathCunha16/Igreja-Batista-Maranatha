import React, { Suspense } from 'react';
import { createLazyFileRoute } from '@tanstack/react-router';
import { Skeleton } from '@mantine/core';
import { HeaderMenu } from '@/components/HeaderMenu';
import { Footer } from '@/components/Footer';
import { GuestCheckoutPage } from '@/features/registrations/components/GuestCheckoutPage';
import { useAuthStore } from '@/store/useAuthStore';
import { useUserProfile } from '@/features/users/hooks/useUserProfile';

/**
 * Inner component for LOGGED-IN users with an incomplete profile.
 * Loaded inside Suspense so it can safely call useSuspenseQuery via useUserProfile.
 */
const IncompleteProfileCheckout: React.FC<{
  eventId: string;
  ticketId: string;
  ticketTitle: string;
  ticketPrice: number;
  requiresAccessCode: boolean;
  eventSlug: string;
}> = ({ eventId, ticketId, ticketTitle, ticketPrice, requiresAccessCode, eventSlug }) => {
  const { data: user } = useUserProfile();

  return (
    <GuestCheckoutPage
      eventId={eventId}
      eventSlug={eventSlug}
      ticket={{
        id: ticketId,
        title: ticketTitle,
        price: ticketPrice,
        requiresAccessCode,
      }}
      mode="incomplete-profile"
      prefillName={user?.fullName ?? undefined}
    />
  );
};

function IngressoCheckoutPage() {
  const { eventId, ticketId } = Route.useParams();
  const { ticketTitle, ticketPrice, requiresAccessCode, eventSlug } = Route.useSearch();
  const accessToken = useAuthStore((s) => s.accessToken);

  return (
    <>
      <HeaderMenu />
      <Suspense fallback={<Skeleton height="100vh" />}>
        {accessToken ? (
          /**
           * Logged-in user with incomplete profile — load their name for the greeting.
           * Profile-complete users never reach this page (PublicEventTickets routes them to the modal).
           */
          <IncompleteProfileCheckout
            eventId={eventId}
            ticketId={ticketId}
            ticketTitle={ticketTitle}
            ticketPrice={ticketPrice}
            requiresAccessCode={requiresAccessCode}
            eventSlug={eventSlug}
          />
        ) : (
          /** Guest (unauthenticated) — show full 2-step form */
          <GuestCheckoutPage
            eventId={eventId}
            eventSlug={eventSlug}
            ticket={{
              id: ticketId,
              title: ticketTitle,
              price: ticketPrice,
              requiresAccessCode,
            }}
            mode="guest"
          />
        )}
      </Suspense>
      <Footer />
    </>
  );
}

export const Route = createLazyFileRoute('/ingresso/$eventId/$ticketId')({
  component: IngressoCheckoutPage,
});
