import { Button, Container, Text, Title, Group, Badge } from '@mantine/core';
import { IconClock, IconMapPin, IconCalendarEvent } from '@tabler/icons-react';
import { useNavigate } from '@tanstack/react-router';
import classes from './HeroHeader.module.css';
import videoSrc from '../assets/video_hero_header.mp4';

export function HeroHeader() {
  const navigate = useNavigate();

  return (
    <div className={classes.root}>
      <video
        className={classes.videoBackground}
        autoPlay
        loop
        muted
        playsInline
      >
        <source src={videoSrc} type="video/mp4" />
      </video>
      <div className={classes.backgroundLayer} />
      <div className={classes.backgroundGlowPrimary} />
      <div className={classes.backgroundGlowSecondary} />
      <div className={classes.backgroundGlowTertiary} />
      <div className={classes.overlay} />
      <Container size="lg" className={classes.container}>
        <div className={classes.content}>
          <Title className={classes.title}>
            BEM-VINDO À<br />
            <span className={classes.highlight}>IGREJA BATISTA MARANATHA</span>
          </Title>

          <Text className={classes.subtitle}>
            Uma família para pertencer
          </Text>

          <Group className={classes.controls} mt="xl">
            <Button
              size="xl"
              radius="xl"
              className={classes.primaryButton}
              onClick={() => navigate({ to: '/sobre' as never })}
            >
              Sobre Nossa Igreja
            </Button>
            <Button
              size="xl"
              radius="xl"
              variant="outline"
              className={classes.secondaryButton}
              onClick={() => navigate({ to: '/cultos' })}
            >
              Assistir Cultos
            </Button>
          </Group>

          <Group className={classes.infoPills} mt="xl" gap="sm">
            <Badge 
              size="lg" 
              radius="sm" 
              className={classes.pill}
              leftSection={<IconClock size={16} />}
            >
              Domingos: 10h e 19h
            </Badge>
            <Badge 
              size="lg" 
              radius="sm" 
              className={classes.pill}
              leftSection={<IconMapPin size={16} />}
            >
              Goiânia - GO
            </Badge>
            <Badge 
              size="lg" 
              radius="sm" 
              className={classes.pill}
              leftSection={<IconCalendarEvent size={16} />}
            >
              Ver Próximos Eventos
            </Badge>
          </Group>
        </div>
      </Container>
    </div>
  );
}
