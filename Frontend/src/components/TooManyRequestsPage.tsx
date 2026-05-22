import { Button, Container, Text, Title, Overlay } from '@mantine/core';
import { useNavigate } from '@tanstack/react-router';
import image from '../assets/429_page_background.webp';
import classes from './NotFoundPage.module.css';

export function TooManyRequestsPage() {
  const navigate = useNavigate();
  return (
    <div className={classes.root} style={{ backgroundImage: `url(${image})` }}>
      <Overlay gradient="linear-gradient(180deg, rgba(0, 0, 0, 0.45) 0%, rgba(0, 0, 0, 0.85) 100%)" opacity={1} zIndex={0} />
      <Container className={classes.inner}>
        <Title className={classes.title}>Muitas Requisições</Title>
        <Text size="lg" className={classes.description}>
          Recebemos um volume muito alto de requisições do seu dispositivo recentemente. Por favor, aguarde alguns instantes antes de tentar novamente.
        </Text>
        <Button variant="white" size="md" mt="xl" className={classes.control} onClick={() => navigate({ to: '/' })}>
          Voltar para a página inicial
        </Button>
      </Container>
    </div>
  );
}
