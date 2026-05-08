import { createLazyFileRoute } from '@tanstack/react-router';
import { AdminEditEvent } from '@/features/events/components/AdminEditEvent';

export const Route = createLazyFileRoute('/admin/eventos/$eventId/editar')({
  component: AdminEditarEventoPage,
});

function AdminEditarEventoPage() {
  const { eventId } = Route.useParams();
  return <AdminEditEvent eventId={eventId} />;
}
