import { Card, Image, Text, Group, Badge, Button, ActionIcon } from "@mantine/core";
import { IconCalendar, IconUser, IconPlayerPlayFilled } from "@tabler/icons-react";
import { Link } from "@tanstack/react-router";
import type { CultoViewResponse } from "../types";
import classes from "./CultoCard.module.css";

interface CultoCardProps {
  culto: CultoViewResponse;
}

export function CultoCard({ culto }: CultoCardProps) {
  const formattedDate = new Date(culto.date).toLocaleDateString('pt-BR', {
    day: '2-digit',
    month: 'long',
    year: 'numeric'
  });

  // Use a placeholder if there is no thumbnail
  const imageSrc = culto.thumbnailUrl || (culto.youtubeVideoId ? `https://img.youtube.com/vi/${culto.youtubeVideoId}/maxresdefault.jpg` : 'https://placehold.co/600x400/1A1A1A/E3BFF7?text=Culto');

  return (
    <Card withBorder radius="md" p="md" className={classes.card}>
      <Card.Section className={classes.imageSection}>
        <Image src={imageSrc} alt={culto.title} height={180} />
        {culto.youtubeVideoId && (
          <div className={classes.playOverlay}>
            <ActionIcon 
              component={Link as any} 
              to={`/cultos/${culto.id}`} 
              variant="filled" 
              color="vibe-purple" 
              size="xl" 
              radius="xl" 
              className={classes.playButton}
            >
              <IconPlayerPlayFilled size={20} />
            </ActionIcon>
          </div>
        )}
      </Card.Section>

      <Card.Section className={classes.section} mt="md">
        <Group justify="space-between">
          <Text fz="lg" fw={700} className={classes.title}>
            {culto.title}
          </Text>
          <Badge size="sm" variant="light" color="vibe-purple">
            Culto
          </Badge>
        </Group>
        
        <Text fz="sm" mt="xs" c="dimmed" lineClamp={2}>
          {culto.description || "Nenhuma descrição disponível."}
        </Text>
      </Card.Section>

      <Card.Section className={classes.section}>
        <Group gap={30}>
          <div>
            <Text c="dimmed" fz="xs" tt="uppercase" fw={700}>
              Data
            </Text>
            <Group gap={5} mt={4}>
              <IconCalendar size={14} color="var(--mantine-color-vibe-purple-4)" />
              <Text fw={500} fz="sm">
                {formattedDate}
              </Text>
            </Group>
          </div>

          <div>
            <Text c="dimmed" fz="xs" tt="uppercase" fw={700}>
              Preletor
            </Text>
            <Group gap={5} mt={4}>
              <IconUser size={14} color="var(--mantine-color-vibe-purple-4)" />
              <Text fw={500} fz="sm">
                {culto.preacherName}
              </Text>
            </Group>
          </div>
        </Group>
      </Card.Section>

      <Group mt="xs">
        <Button 
          component={Link as any} 
          to={`/cultos/${culto.id}`} 
          radius="md" 
          style={{ flex: 1 }} 
          variant="light" 
          color="vibe-purple"
        >
          Ver Detalhes
        </Button>
      </Group>
    </Card>
  );
}
