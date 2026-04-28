import { useCallback } from 'react';
import { Text, Group, Badge, Stack, ActionIcon, Box, Avatar } from '@mantine/core';
import { IconPinFilled, IconCalendar, IconEdit, IconTrash, IconBuildingChurch } from '@tabler/icons-react';
import type { NoticeViewResponse } from '../types';
import classes from './NoticeCard.module.css';

interface NoticeCardProps {
  notice: NoticeViewResponse;
  isAdmin?: boolean;
  onEdit?: (notice: NoticeViewResponse) => void;
  onDelete?: (notice: NoticeViewResponse) => void;
}

export function NoticeCard({ notice, isAdmin = false, onEdit, onDelete }: NoticeCardProps) {
  const formattedDate = useCallback(
    () =>
      new Date(notice.createdAt).toLocaleDateString('pt-BR', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
      }),
    [notice.createdAt]
  );

  const handleEdit = useCallback(() => onEdit?.(notice), [notice, onEdit]);
  const handleDelete = useCallback(() => onDelete?.(notice), [notice, onDelete]);

  if (notice.highlighted && notice.imageUrl) {
    return <HeroNoticeCard notice={notice} isAdmin={isAdmin} onEdit={handleEdit} onDelete={handleDelete} formattedDate={formattedDate()} />;
  }

  if (notice.highlighted) {
    return <HighlightedTextCard notice={notice} isAdmin={isAdmin} onEdit={handleEdit} onDelete={handleDelete} formattedDate={formattedDate()} />;
  }

  return <RegularNoticeCard notice={notice} isAdmin={isAdmin} onEdit={handleEdit} onDelete={handleDelete} formattedDate={formattedDate()} />;
}

// ─── Hero Card (highlighted + image) ─────────────────────────────────────────
interface InnerCardProps {
  notice: NoticeViewResponse;
  isAdmin: boolean;
  onEdit: () => void;
  onDelete: () => void;
  formattedDate: string;
}

function HeroNoticeCard({ notice, isAdmin, onEdit, onDelete, formattedDate }: InnerCardProps) {
  return (
    <div className={classes.heroCard}>
      {/* Blurred background image */}
      <div
        className={classes.heroBackground}
        style={{ backgroundImage: `url(${notice.imageUrl})` }}
      />
      <div className={classes.heroOverlay} />

      {/* Image positioned right */}
      <img
        src={notice.imageUrl}
        alt={notice.title}
        className={classes.heroImage}
      />

      <div className={classes.heroContent}>
        <Stack gap="md" style={{ flex: 1 }}>
          <Group gap="xs">
            <Badge
              variant="filled"
              color="vibe-purple"
              size="sm"
              leftSection={<IconPinFilled size={9} />}
            >
              Destaque
            </Badge>
          </Group>

          <Text
            className={classes.heroTitle}
          >
            {notice.title}
          </Text>

          <Text className={classes.heroExcerpt} lineClamp={5}>
            {notice.content}
          </Text>

          <Group justify="space-between" align="center">
            <Group gap="xs">
              <IconCalendar size={13} color="rgba(255,255,255,0.5)" />
              <Text size="xs" style={{ color: 'rgba(255,255,255,0.5)' }}>
                {formattedDate}
              </Text>
            </Group>

            {isAdmin && (
              <Group gap={4}>
                <ActionIcon size="sm" variant="subtle" color="white" onClick={onEdit}>
                  <IconEdit size={14} />
                </ActionIcon>
                <ActionIcon size="sm" variant="subtle" color="red" onClick={onDelete}>
                  <IconTrash size={14} />
                </ActionIcon>
              </Group>
            )}
          </Group>
        </Stack>
      </div>
    </div>
  );
}

// ─── Highlighted text-only card ───────────────────────────────────────────────
function HighlightedTextCard({ notice, isAdmin, onEdit, onDelete, formattedDate }: InnerCardProps) {
  return (
    <div className={classes.highlightCard}>
      <div className={classes.highlightAccent} />
      <Stack gap="sm" className={classes.highlightContent}>
        <Group justify="space-between">
          <Badge
            variant="light"
            color="vibe-purple"
            size="sm"
            leftSection={<IconPinFilled size={9} />}
          >
            Destaque
          </Badge>
          {isAdmin && (
            <Group gap={4}>
              <ActionIcon size="sm" variant="subtle" color="blue" onClick={onEdit}>
                <IconEdit size={14} />
              </ActionIcon>
              <ActionIcon size="sm" variant="subtle" color="red" onClick={onDelete}>
                <IconTrash size={14} />
              </ActionIcon>
            </Group>
          )}
        </Group>

        <Text className={classes.highlightTitle}>{notice.title}</Text>
        <Text size="sm" c="dimmed" style={{ lineHeight: 1.7, whiteSpace: 'pre-wrap' }}>
          {notice.content}
        </Text>

        <Group gap="xs" mt={4}>
          <IconCalendar size={12} color="var(--mantine-color-dimmed)" />
          <Text size="xs" c="dimmed">{formattedDate}</Text>
        </Group>
      </Stack>
    </div>
  );
}

// ─── Regular feed card ────────────────────────────────────────────────────────
function RegularNoticeCard({ notice, isAdmin, onEdit, onDelete, formattedDate }: InnerCardProps) {
  return (
    <div className={classes.feedCard}>
      {/* Author avatar area (church icon) */}
      <div className={classes.feedAvatar}>
        <Avatar size={40} radius="xl" color="vibe-purple" variant="filled">
          <IconBuildingChurch size={20} />
        </Avatar>
        <div className={classes.feedLine} />
      </div>

      {/* Content */}
      <div className={classes.feedBody}>
        <Group justify="space-between" mb="xs">
          <Group gap="xs">
            <Text size="sm" fw={600} c="white">Igreja Maranatha</Text>
            <Text size="xs" c="dimmed">· {formattedDate}</Text>
          </Group>
          {isAdmin && (
            <Group gap={4}>
              <ActionIcon size="sm" variant="subtle" color="blue" onClick={onEdit}>
                <IconEdit size={14} />
              </ActionIcon>
              <ActionIcon size="sm" variant="subtle" color="red" onClick={onDelete}>
                <IconTrash size={14} />
              </ActionIcon>
            </Group>
          )}
        </Group>

        <Text className={classes.feedTitle} mb="xs">{notice.title}</Text>
        <Text size="sm" c="dimmed" style={{ lineHeight: 1.7, whiteSpace: 'pre-wrap' }}>
          {notice.content}
        </Text>

        {notice.imageUrl && (
          <Box className={classes.feedImage}>
            <img src={notice.imageUrl} alt={notice.title} />
          </Box>
        )}
      </div>
    </div>
  );
}
