import { createFileRoute } from '@tanstack/react-router';

type BillingSearch = {
  guest?: boolean;
  email?: string;
};

export const Route = createFileRoute('/pagamento/$billingId')({
  validateSearch: (search: Record<string, unknown>): BillingSearch => ({
    guest: search.guest === 'true' || search.guest === true ? true : undefined,
    email: (search.email as string) || undefined,
  }),
});
