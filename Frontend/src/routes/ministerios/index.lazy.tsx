import { createLazyFileRoute } from '@tanstack/react-router';
import { HeaderMenu } from '@/components/HeaderMenu';
import { Footer } from '@/components/Footer';
import { MinistriesList } from '@/features/ministries/components/MinistriesList';

function MinisteriosPage() {
  return (
    <>
      <HeaderMenu />
      <div style={{ minHeight: '100vh', backgroundColor: 'var(--mantine-color-body)' }}>
        <MinistriesList />
      </div>
      <Footer />
    </>
  );
}

export const Route = createLazyFileRoute('/ministerios/')({
  component: MinisteriosPage,
});
