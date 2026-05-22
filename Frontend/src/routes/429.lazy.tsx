import { createLazyFileRoute } from '@tanstack/react-router';
import { TooManyRequestsPage } from '@/components/TooManyRequestsPage';

export const Route = createLazyFileRoute('/429')({
  component: TooManyRequestsPage,
});
