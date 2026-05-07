import { createLazyFileRoute } from '@tanstack/react-router';
import { AdminCreateEvent } from '@/features/events/components/AdminCreateEvent';

export const Route = createLazyFileRoute('/admin/eventos/novo')({
  component: AdminCreateEvent,
});
