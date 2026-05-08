import { Card, Image, Text, Group, Badge, Button, ActionIcon } from "@mantine/core";
import { IconCalendar, IconPhoto } from "@tabler/icons-react";
import { useNavigate } from "@tanstack/react-router";
import type { AlbumViewResponse } from "../types";
import classes from "./AlbumCard.module.css";

interface AlbumCardProps {
  album: AlbumViewResponse;
}

export function AlbumCard({ album }: AlbumCardProps) {
  const navigate = useNavigate();
  const formattedDate = new Date(album.createdAt).toLocaleDateString("pt-BR", {
    day: "2-digit",
    month: "long",
    year: "numeric",
  });

  const coverSrc =
    album.coverPhotoUrl ||
    "https://placehold.co/600x400/1A1A1A/E3BFF7?text=Álbum";

  return (
    <Card
      withBorder
      radius="md"
      p="md"
      className={classes.card}
      aria-label={`Abrir album ${album.title}`}
      onClick={() => navigate({ to: "/galeria/$albumId", params: { albumId: album.id } })}
    >
      <Card.Section className={classes.imageSection}>
        <div className={classes.imageLink}>
          <Image src={coverSrc} alt={album.title} height={220} />
        </div>
        <div className={classes.viewOverlay}>
          <ActionIcon
            variant="filled"
            color="vibe-purple"
            size="xl"
            radius="xl"
            className={classes.viewButton}
            tabIndex={-1}
            aria-hidden="true"
          >
            <IconPhoto size={20} />
          </ActionIcon>
        </div>
      </Card.Section>

      <Card.Section className={classes.section} mt="md">
        <Group justify="space-between">
          <Text
            fz="lg"
            fw={700}
            className={`${classes.title} ${classes.titleLink}`}
            lineClamp={2}
          >
            {album.title}
          </Text>
          <Badge size="sm" variant="light" color="vibe-purple">
            Álbum
          </Badge>
        </Group>

        {album.description && (
          <Text fz="sm" mt="xs" c="dimmed" lineClamp={2}>
            {album.description}
          </Text>
        )}
      </Card.Section>

      <Card.Section className={classes.section}>
        <Group gap={30}>
          <div>
            <Text c="dimmed" fz="xs" tt="uppercase" fw={700}>
              Publicado em
            </Text>
            <Group gap={5} mt={4}>
              <IconCalendar
                size={14}
                color="var(--mantine-color-vibe-purple-4)"
              />
              <Text fw={500} fz="sm">
                {formattedDate}
              </Text>
            </Group>
          </div>
        </Group>
      </Card.Section>

      <Group mt="xs" grow>
        <Button
          radius="md"
          variant="light"
          color="vibe-purple"
          tabIndex={-1}
        >
          Ver Fotos
        </Button>
      </Group>
    </Card>
  );
}
