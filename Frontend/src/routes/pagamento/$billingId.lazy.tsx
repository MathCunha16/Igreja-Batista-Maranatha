import { createLazyFileRoute } from '@tanstack/react-router';
import { PixPaymentPage } from '@/features/billing/components/PixPaymentPage';

function BillingPage() {
  const { billingId } = Route.useParams();
  const { guest } = Route.useSearch();
  return <PixPaymentPage billingId={billingId} isGuestMode={guest} />;
}

export const Route = createLazyFileRoute('/pagamento/$billingId')({
  component: BillingPage,
});
