import { createLazyFileRoute } from '@tanstack/react-router';
import { AdminEventsList } from '@/features/events/components/AdminEventsList';

export const Route = createLazyFileRoute('/admin/eventos/')({
  component: AdminEventsList,
});
