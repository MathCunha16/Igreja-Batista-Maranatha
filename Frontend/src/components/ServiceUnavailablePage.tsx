import { Button, Container, Text, Title, Overlay } from '@mantine/core';
import { useNavigate } from '@tanstack/react-router';
import image from '../assets/503_page_background.webp';
import classes from './NotFoundPage.module.css';

export function ServiceUnavailablePage() {
  const navigate = useNavigate();
  return (
    <div className={classes.root} style={{ backgroundImage: `url(${image})` }}>
      <Overlay gradient="linear-gradient(180deg, rgba(0, 0, 0, 0.45) 0%, rgba(0, 0, 0, 0.85) 100%)" opacity={1} zIndex={0} />
      <Container className={classes.inner}>
        <Title className={classes.title}>Serviço Indisponível</Title>
        <Text size="lg" className={classes.description}>
          O nosso sistema está temporariamente fora do ar para manutenção ou enfrentando instabilidades. Estamos trabalhando duro para resolver isso o mais rápido possível. Por favor, tente novamente em alguns minutos.
        </Text>
        <Button variant="white" size="md" mt="xl" className={classes.control} onClick={() => navigate({ to: '/' })}>
          Tentar Novamente
        </Button>
      </Container>
    </div>
  );
}
