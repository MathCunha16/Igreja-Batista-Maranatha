import { Container, Text, Title, Button, Grid } from '@mantine/core';
import { IconMapPin, IconClock, IconBrandWhatsapp, IconMessageCircle } from '@tabler/icons-react';
import classes from './JoinUs.module.css';

export function JoinUs() {
  const whatsappNumber = "55000000000"; 
  const whatsappMessage = encodeURIComponent("Olá! Gostaria de saber mais sobre a Igreja Batista Maranatha e seus cultos.");

  return (
    <section className={classes.wrapper} id="mapa-localizacao">
      <Container size="lg">
        <div className={classes.header}>
          <Text className={classes.sectionSubtitle}>Venha nos Visitar!</Text>
          <Title className={classes.sectionMainTitle}>Faça Parte da Família Maranatha</Title>
        </div>

        <div className={classes.card}>
          <div className={classes.mapWrapper}>
            <iframe
              src="https://maps.google.com/maps?width=100%25&height=600&hl=pt-BR&q=Igreja%20Batista%20Maranatha,%20Rua%20Presidente%20Tyler,%20R.%20L-14,%20QD%2079%20-%20St.%20Garavelo,%20Goi%C3%A2nia%20-%20GO&t=&z=16&ie=UTF8&iwloc=B&output=embed"
              className={classes.iframeMap}
              allowFullScreen={false}
              loading="lazy"
              referrerPolicy="no-referrer-when-downgrade"
              title="Localização da Igreja"
            ></iframe>
          </div>
          
          <div className={classes.detailsWrapper}>
            <Grid gutter={40} align="center">
              <Grid.Col span={{ base: 12, md: 7 }}>
                <div className={classes.infoRow}>
                  <div className={classes.iconWrapper}>
                    <IconMapPin size={24} stroke={1.5} />
                  </div>
                  <div>
                    <Text className={classes.infoTitle}>Endereço</Text>
                    <Text className={classes.infoText}>
                      <b>Igreja Batista Maranatha</b><br />
                      Rua Presidente Tyler, R. L-14, QD 79<br />
                      St. Garavelo, Goiânia - GO, 74354-015
                    </Text>
                  </div>
                </div>

                <div className={classes.infoRow}>
                  <div className={classes.iconWrapper}>
                    <IconClock size={24} stroke={1.5} />
                  </div>
                  <div>
                    <Text className={classes.infoTitle}>Horários dos Cultos</Text>
                    <Text className={classes.infoText}>
                      Sábado: Encontro de Jovens às 10h<br />
                      Domingo: Culto às 10h e 19h<br />
                    </Text>
                  </div>
                </div>
              </Grid.Col>

              <Grid.Col span={{ base: 12, md: 5 }}>
                <div className={classes.infoRow}>
                  <div className={classes.iconWrapper}>
                    <IconMessageCircle size={24} stroke={1.5} />
                  </div>
                  <div>
                    <Text className={classes.infoTitle}>Fale Conosco</Text>
                    <Text className={classes.infoText} mb="md">
                      Ficou com alguma dúvida ou precisa de suporte? Entre em contato agora mesmo e fale com a nossa equipe.
                    </Text>
                    <Button
                      component="a"
                      href={`https://wa.me/${whatsappNumber}?text=${whatsappMessage}`}
                      target="_blank"
                      rel="noopener noreferrer"
                      size="md"
                      radius="md"
                      color="teal.8"
                      leftSection={<IconBrandWhatsapp size={22} stroke={1.5} />}
                    >
                      Iniciar Conversa
                    </Button>
                  </div>
                </div>
              </Grid.Col>
            </Grid>
          </div>

        </div>
      </Container>
    </section>
  );
}
