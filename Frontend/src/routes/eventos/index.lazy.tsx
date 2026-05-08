import { createLazyFileRoute } from '@tanstack/react-router';
import { HeaderMenu } from '@/components/HeaderMenu';
import { Footer } from '@/components/Footer';
import { EventsList } from '@/features/events/components/EventsList';

function EventosPage() {
  return (
    <>
      <HeaderMenu />
      <div style={{ minHeight: '100vh', backgroundColor: 'var(--mantine-color-body)' }}>
        <EventsList />
      </div>
      <Footer />
    </>
  );
}

export const Route = createLazyFileRoute('/eventos/')({
  component: EventosPage,
});
