import { Container, Title, Text, Group, Badge, Paper, Grid, Stack, ThemeIcon, Box, Button } from "@mantine/core";
import { IconCalendar, IconMusic, IconMicrophone2, IconArrowLeft, IconPhoto } from "@tabler/icons-react";
import { useNavigate } from "@tanstack/react-router";
import { useCulto } from "../hooks/useCultos";

export function CultoDetail({ cultoId }: { cultoId: string }) {
  const navigate = useNavigate();
  const { data: culto } = useCulto(cultoId);

  const formattedDate = new Date(culto.date).toLocaleDateString('pt-BR', {
    weekday: 'long',
    day: '2-digit',
    month: 'long',
    year: 'numeric'
  });

  return (
    <Container size="lg" py="xl">
      <Button
        variant="subtle"
        color="gray"
        leftSection={<IconArrowLeft size={16} />}
        mb="md"
        px={0}
        onClick={() => navigate({ to: '/cultos' })}
      >
        Voltar para Cultos
      </Button>
      
      <Group justify="space-between" mb="lg">
        <Badge size="lg" color="vibe-purple" variant="light">
          Culto
        </Badge>
        <Group gap="md">
          <Group gap="xs" c="dimmed">
            <IconCalendar size={18} />
            <Text size="sm">{formattedDate}</Text>
          </Group>
        </Group>
      </Group>

      <Title order={1} mb="xl" style={{ color: "var(--mantine-color-white)" }}>
        {culto.title}
      </Title>

      <Grid gutter="xl">
        <Grid.Col span={{ base: 12, md: 8 }}>
          {culto.youtubeVideoId ? (
            <Paper shadow="glow" radius="md" style={{ aspectRatio: '16/9', overflow: 'hidden' }} mb="xl">
              <iframe
                width="100%"
                height="100%"
                src={`https://www.youtube.com/embed/${culto.youtubeVideoId}`}
                title={culto.title}
                frameBorder="0"
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                allowFullScreen
              />
            </Paper>
          ) : culto.thumbnailUrl ? (
            <Paper shadow="glow" radius="md" style={{ overflow: 'hidden' }} mb="xl">
              <img src={culto.thumbnailUrl} alt={culto.title} style={{ width: '100%', display: 'block' }} />
            </Paper>
          ) : null}

          <Paper withBorder radius="md" p="xl" bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
            <Title order={3} mb="md">Sobre a Mensagem</Title>
            <Text style={{ whiteSpace: 'pre-line' }} c="dark.0" lh={1.6}>
              {culto.description || "Nenhuma descrição disponível para esta mensagem."}
            </Text>
          </Paper>
        </Grid.Col>

        <Grid.Col span={{ base: 12, md: 4 }}>
          <Stack gap="lg">
            <Paper withBorder radius="md" p="md" bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
              <Group wrap="nowrap">
                <ThemeIcon size={50} radius="md" color="vibe-purple" variant="light">
                  <IconMicrophone2 size={28} />
                </ThemeIcon>
                <div>
                  <Text size="xs" tt="uppercase" fw={700} c="dimmed">Preletor</Text>
                  <Text fw={600} size="lg">{culto.preacherName}</Text>
                </div>
              </Group>
            </Paper>

            {culto.linkedAlbumId && (
              <Paper withBorder radius="md" p="md" bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
                <Group gap="xs" mb="sm">
                  <ThemeIcon size={36} radius="md" color="vibe-purple" variant="light">
                    <IconPhoto size={20} />
                  </ThemeIcon>
                  <Title order={4}>Álbum de Fotos</Title>
                </Group>
                <Text size="sm" c="dimmed" mb="md">
                  Confira os registros fotográficos desse culto especial em nossa galeria.
                </Text>
                <Button 
                  onClick={() => navigate({ to: `/galeria/${culto.linkedAlbumId}` })}
                  fullWidth 
                  variant="light" 
                  color="vibe-purple"
                >
                  Visualizar Fotos
                </Button>
              </Paper>
            )}

            {culto.setList && culto.setList.length > 0 && (
              <Paper withBorder radius="md" p="md" bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
                <Group gap="xs" mb="md">
                  <IconMusic size={20} color="var(--mantine-color-vibe-purple-4)" />
                  <Title order={4}>Louvores</Title>
                </Group>
                <Stack gap="xs">
                  {culto.setList
                    .sort((a, b) => a.position - b.position)
                    .map((item) => (
                      <Box key={item.songId} py="xs" style={{ borderBottom: '1px solid var(--mantine-color-dark-6)' }}>
                        <Text fw={600} size="sm">{item.position}. {item.title}</Text>
                        <Text size="xs" c="dimmed" mt={2}>{item.artist}</Text>
                      </Box>
                    ))}
                </Stack>
              </Paper>
            )}

            {culto.documentUrl && (
              <Paper withBorder radius="md" p="md" bg="dark.7" style={{ borderColor: 'var(--mantine-color-dark-6)' }}>
                <Title order={4} mb="sm">Materiais de Apoio</Title>
                <Text size="sm" c="dimmed" mb="md">
                  Acesse o esboço ou material complementar desta mensagem.
                </Text>
                <Button 
                  component="a" 
                  href={culto.documentUrl} 
                  target="_blank" 
                  fullWidth 
                  variant="light" 
                  color="vibe-purple"
                >
                  Abrir Documento
                </Button>
              </Paper>
            )}
          </Stack>
        </Grid.Col>
      </Grid>
    </Container>
  );
}
