import { createLazyFileRoute } from '@tanstack/react-router';
import { AdminViewEvent } from '@/features/events/components/AdminViewEvent';

export const Route = createLazyFileRoute('/admin/eventos/$eventId/')({
  component: AdminViewEventoPage,
});

function AdminViewEventoPage() {
  const { eventId } = Route.useParams();
  return <AdminViewEvent eventId={eventId} />;
}
