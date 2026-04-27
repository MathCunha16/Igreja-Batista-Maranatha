import { createLazyFileRoute } from '@tanstack/react-router';
import { lazy, Suspense } from 'react';
import { HeaderMenu } from '@/components/HeaderMenu';
import { Footer } from '@/components/Footer';
import { Center, Loader, Space } from '@mantine/core';

const CultoDetail = lazy(() => import('@/features/cultos/components/CultoDetail').then(m => ({ default: m.CultoDetail })));

function CultoPage() {
  const { cultoId } = Route.useParams();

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
          <CultoDetail cultoId={cultoId} />
        </Suspense>
      </main>
      
      <Footer />
    </>
  );
}

export const Route = createLazyFileRoute('/cultos/$cultoId')({
  component: CultoPage,
});
