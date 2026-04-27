import { createLazyFileRoute } from '@tanstack/react-router';
import { lazy, Suspense } from 'react';
import { HeaderMenu } from '@/components/HeaderMenu';
import { Footer } from '@/components/Footer';
import { Center, Loader, Space } from '@mantine/core';

// Lazy load the feature component
const CultosGrid = lazy(() => import('@/features/cultos/components/CultosGrid').then(m => ({ default: m.CultosGrid })));

function CultosPage() {
  return (
    <>
      <HeaderMenu />
      
      <main style={{ minHeight: 'calc(100vh - 300px)' }}>
        <Suspense 
          fallback={
            <Center py={100}>
              <Loader color="vibe-purple" type="bars" />
            </Center>
          }
        >
          <CultosGrid />
        </Suspense>
      </main>
      
      <Footer />
    </>
  );
}

export const Route = createLazyFileRoute('/cultos/')({
  component: CultosPage,
});
