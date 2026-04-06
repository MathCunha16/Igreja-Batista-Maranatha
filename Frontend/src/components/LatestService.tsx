import { useState } from 'react';
import { Container, Grid, Text, Title, Modal, AspectRatio } from '@mantine/core';
import { IconPlayerPlayFilled } from '@tabler/icons-react';
import classes from './LatestService.module.css';
import placeholderImage from '../assets/mock_background_latest_service.png';

export function LatestService() {
  const [opened, setOpened] = useState(false);

  // Substituir este ID pelo ID do vídeo do culto no YouTube
  const videoId = "jfKfPfyJRdk"; 

  return (
    <section className={classes.wrapper}>
      <Container size="lg" className={classes.inner}>
        <div className={classes.header}>
          <Text className={classes.sectionSubtitle}>Nossos Cultos</Text>
          <Title className={classes.sectionMainTitle}>Culto em Destaque</Title>
        </div>

        <Grid gutter={50} align="center">
          
          <Grid.Col span={{ base: 12, md: 5 }}>
            <Title className={classes.title}>
              Último Culto
            </Title>
            <Text className={classes.description}>
              Não pôde estar conosco presencialmente? Não se preocupe! Deus tem uma palavra especial para o seu coração hoje. Aperte o play e seja edificado através do nosso último culto ministrado em nossa igreja.
            </Text>
          </Grid.Col>

          <Grid.Col span={{ base: 12, md: 7 }}>
            <div className={classes.imageWrapper} onClick={() => setOpened(true)}>
              <img 
                src={placeholderImage} 
                alt="Thumbnail do último culto" 
                className={classes.thumbnailImage} 
              />
              <div className={classes.playOverlay}>
                <div className={classes.playButton}>
                  <IconPlayerPlayFilled size={36} className={classes.playIcon} />
                </div>
              </div>
            </div>
          </Grid.Col>

        </Grid>
      </Container>

      <Modal 
        opened={opened} 
        onClose={() => setOpened(false)} 
        size="70rem"
        centered
        padding={0}
        withCloseButton={false}
        styles={{
          content: { backgroundColor: 'transparent', boxShadow: 'none' },
          body: { padding: 0 }
        }}
      >
        <AspectRatio ratio={16 / 9}>
          <iframe
            src={opened ? `https://www.youtube.com/embed/${videoId}?autoplay=1` : ''}
            title="Último Culto"
            frameBorder="0"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
            allowFullScreen
            style={{ borderRadius: '16px' }}
          />
        </AspectRatio>
      </Modal>
    </section>
  );
}
