import { createLazyFileRoute } from '@tanstack/react-router';
import { PixPaymentPage } from '@/features/billing/components/PixPaymentPage';

function BillingPage() {
  const { billingId } = Route.useParams();
  return <PixPaymentPage billingId={billingId} />;
}

export const Route = createLazyFileRoute('/pagamento/$billingId')({
  component: BillingPage,
});
