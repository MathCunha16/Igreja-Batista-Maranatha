import { Button, Container, Text, Title, Overlay } from '@mantine/core';
import { useNavigate } from '@tanstack/react-router';
import image from '../assets/404_page_background.webp';
import classes from './NotFoundPage.module.css';

export function NotFoundPage() {
  const navigate = useNavigate();
  return (
    <div className={classes.root} style={{ backgroundImage: `url(${image})` }}>
      <Overlay gradient="linear-gradient(180deg, rgba(0, 0, 0, 0.45) 0%, rgba(0, 0, 0, 0.85) 100%)" opacity={1} zIndex={0} />
      <Container className={classes.inner}>
        <Title className={classes.title}>Algo não está certo...</Title>
        <Text size="lg" className={classes.description}>
          A página que você está tentando abrir não existe. Você pode ter digitado o endereço incorretamente ou a página foi movida para outro URL. Se você acha que isso é um erro, entre em contato com o suporte.
        </Text>
        <Button variant="white" size="md" mt="xl" className={classes.control} onClick={() => navigate({ to: '/' })}>
          Voltar para a página inicial
        </Button>
      </Container>
    </div>
  );
}
