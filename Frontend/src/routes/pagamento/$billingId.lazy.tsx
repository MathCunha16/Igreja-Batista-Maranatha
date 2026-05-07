import { createLazyFileRoute } from '@tanstack/react-router';
import { PixPaymentPage } from '@/features/billing/components/PixPaymentPage';

export const Route = createLazyFileRoute('/pagamento/$billingId')({
  component: () => {
    const { billingId } = Route.useParams();
    return <PixPaymentPage billingId={billingId} />;
  },
});
