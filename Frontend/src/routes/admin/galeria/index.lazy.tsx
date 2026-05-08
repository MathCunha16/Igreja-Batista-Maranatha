import { createLazyFileRoute } from "@tanstack/react-router";
import {
  Badge,
  Button,
  Card,
  Group,
  Image,
  SimpleGrid,
  Stack,
  Text,
  Title,
} from "@mantine/core";
import { IconCalendar, IconPlus } from "@tabler/icons-react";
import { useNavigate } from "@tanstack/react-router";
import { useAlbums } from "@/features/albums/hooks/useAlbums";

export const Route = createLazyFileRoute("/admin/galeria/")({
  component: AdminGaleriaPage,
});

function AdminGaleriaPage() {
  const navigate = useNavigate();
  const { data } = useAlbums(0, 50);

  return (
    <Stack gap="xl">
      <Group justify="space-between" align="flex-start">
        <div>
          <Title order={2} c="white">
            Gerenciar albums
          </Title>
          <Text c="dimmed" mt={6} maw={720}>
            Clique em um album para abrir a visao completa com informacoes, edicao e o gerenciamento das fotos no mesmo fluxo.
          </Text>
        </div>

        <Button
          leftSection={<IconPlus size={16} />}
          color="vibe-purple"
          onClick={() => navigate({ to: "/admin/galeria/novo" })}
        >
          Novo album
        </Button>
      </Group>

      {!data || data.content.length === 0 ? (
        <Card radius="xl" bg="dark.7" withBorder padding="xl">
          <Text c="dimmed" ta="center">
            Nenhum album cadastrado ainda.
          </Text>
        </Card>
      ) : (
        <SimpleGrid cols={{ base: 1, sm: 2, xl: 3 }} spacing="lg">
          {data.content.map((album) => {
            const coverSrc =
              album.coverPhotoUrl ||
              "https://placehold.co/800x600/1A1A1A/E3BFF7?text=Album";

            return (
              <Card
                key={album.id}
                radius="xl"
                bg="dark.7"
                withBorder
                padding="md"
                style={{ cursor: "pointer" }}
                onClick={() =>
                  navigate({
                    to: "/admin/galeria/$albumId/fotos",
                    params: { albumId: album.id },
                  })
                }
              >
                <Card.Section>
                  <Image src={coverSrc} alt={album.title} h={220} fit="cover" />
                </Card.Section>

                <Stack gap="sm" mt="md">
                  <Group justify="space-between" align="flex-start" wrap="nowrap">
                    <Title order={4} c="white" style={{ overflowWrap: "anywhere" }}>
                      {album.title}
                    </Title>
                    <Badge color="vibe-purple" variant="light">
                      Album
                    </Badge>
                  </Group>

                  <Text c="dimmed" size="sm" lineClamp={2} style={{ minHeight: 42 }}>
                    {album.description || "Sem descricao cadastrada."}
                  </Text>

                  <Group gap="xs" c="dimmed">
                    <IconCalendar size={14} />
                    <Text size="sm">
                      {new Date(album.createdAt).toLocaleDateString("pt-BR")}
                    </Text>
                  </Group>
                </Stack>
              </Card>
            );
          })}
        </SimpleGrid>
      )}
    </Stack>
  );
}
