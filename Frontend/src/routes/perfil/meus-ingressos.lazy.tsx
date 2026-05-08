import { createLazyFileRoute } from '@tanstack/react-router';
import { HeaderMenu } from '@/components/HeaderMenu';
import { Footer } from '@/components/Footer';
import { MyRegistrations } from '@/features/registrations/components/MyRegistrations';

function MeusIngressosPage() {
  return (
    <>
      <HeaderMenu />
      <div style={{ minHeight: '100vh', backgroundColor: 'var(--mantine-color-body)', paddingTop: '2rem' }}>
        <MyRegistrations />
      </div>
      <Footer />
    </>
  );
}

export const Route = createLazyFileRoute('/perfil/meus-ingressos')({
  component: MeusIngressosPage,
});
