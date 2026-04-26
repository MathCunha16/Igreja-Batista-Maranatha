import { Container, Text, Title, Button } from '@mantine/core';
import { IconCalendarEvent, IconArrowRight } from '@tabler/icons-react';
import { useNavigate } from '@tanstack/react-router';
import classes from './NextEvent.module.css';
import jovens_background from '../assets/mock_encontro_resgate_background.jpg';

export function NextEvent() {
  const navigate = useNavigate();

  return (
    <section className={classes.wrapper}>
      <Container size="lg">
        <div className={classes.header}>
          <Text className={classes.sectionSubtitle}>Agenda e Atividades</Text>
          <Title className={classes.sectionMainTitle}>Próximo Evento</Title>
        </div>

        <div className={classes.card}>
          <div 
            className={classes.image} 
            style={{ backgroundImage: `url(${jovens_background})` }}
          />
          <div className={classes.overlay} />
          
          <div className={classes.content}>
            <div className={classes.badge}>Próximo Evento</div>
            
            <div className={classes.dateRow}>
              <IconCalendarEvent size={28} stroke={1.5} />
              <Text className={classes.dateText}>15 de Novembro, às 19:30</Text>
            </div>
            
            <Title className={classes.title}>Encontro Resgate</Title>
            
            <Text className={classes.description}>
              Um final de semana com muita comunhão, louvor e adoração. Venha viver um momento poderoso e ter a sua vida transformada! Convide seus amigos e participe.
            </Text>
            
            <Button
              variant="white"
              color="dark"
              size="lg"
              radius="md"
              rightSection={<IconArrowRight size={20} />}
              onClick={() => navigate({ to: '/eventos' as any })}
              style={{ color: 'var(--mantine-color-vibe-purple-9)', fontWeight: 700 }}
            >
              Ver todos os eventos
            </Button>
          </div>
        </div>
      </Container>
    </section>
  );
}
