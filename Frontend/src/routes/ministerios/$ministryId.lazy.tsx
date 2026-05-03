import { createLazyFileRoute } from '@tanstack/react-router';
import { HeaderMenu } from '@/components/HeaderMenu';
import { Footer } from '@/components/Footer';
import { MinistryDetails } from '@/features/ministries/components/MinistryDetails';

function MinisterioDetailsPage() {
  const { ministryId } = Route.useParams();

  return (
    <>
      <HeaderMenu />
      <div style={{ minHeight: '100vh', backgroundColor: 'var(--mantine-color-body)' }}>
        <MinistryDetails ministryId={ministryId} />
      </div>
      <Footer />
    </>
  );
}

export const Route = createLazyFileRoute('/ministerios/$ministryId')({
  component: MinisterioDetailsPage,
});
