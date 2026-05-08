import { createLazyFileRoute } from '@tanstack/react-router';
import { HeaderMenu } from '@/components/HeaderMenu';
import { Footer } from '@/components/Footer';
import { EventDetails } from '@/features/events/components/EventDetails';

function EventoDetailsPage() {
  const { eventSlug } = Route.useParams();

  return (
    <>
      <HeaderMenu />
      <div style={{ minHeight: '100vh', backgroundColor: 'var(--mantine-color-body)' }}>
        <EventDetails eventSlug={eventSlug} />
      </div>
      <Footer />
    </>
  );
}

export const Route = createLazyFileRoute('/eventos/$eventSlug')({
  component: EventoDetailsPage,
});
