import { createLazyFileRoute } from '@tanstack/react-router';
import { ServiceUnavailablePage } from '@/components/ServiceUnavailablePage';

export const Route = createLazyFileRoute('/503')({
  component: ServiceUnavailablePage,
});
