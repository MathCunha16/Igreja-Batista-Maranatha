import { createFileRoute } from '@tanstack/react-router';

export const Route = createFileRoute('/ingresso/$eventId/$ticketId')({
  validateSearch: (search: Record<string, unknown>) => ({
    ticketTitle: (search.ticketTitle as string) ?? 'Ingresso',
    ticketPrice: (() => {
      const p = Number(search.ticketPrice);
      return Number.isFinite(p) ? p : 0;
    })(),
    requiresAccessCode: search.requiresAccessCode === 'true' || search.requiresAccessCode === true,
    eventSlug: (search.eventSlug as string) ?? '',
  }),
});
