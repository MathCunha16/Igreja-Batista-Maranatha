import type { Dispatch, SetStateAction } from "react";
import { Suspense, useState, useCallback, useEffect } from "react";
import {
  Container,
  Title,
  Text,
  Group,
  Badge,
  Button,
  Pagination,
  ActionIcon,
} from "@mantine/core";
import {
  IconArrowLeft,
  IconCalendar,
  IconMaximize,
  IconX,
  IconChevronLeft,
  IconChevronRight,
  IconExternalLink,
} from "@tabler/icons-react";
import { useNavigate } from "@tanstack/react-router";
import { useAlbum, useAlbumPhotos } from "../hooks/useAlbums";
import type { PhotoViewResponse } from "../types";
import classes from "./AlbumDetail.module.css";

interface AlbumDetailProps {
  albumId: string;
}

const CAPTION_PREVIEW_LENGTH = 90;

interface ExpandableTextProps {
  text: string;
  color?: string;
  size?: string;
  lineClamp?: number;
  previewLength?: number;
  className?: string;
}

function ExpandableText({
  text,
  color = "white",
  size = "sm",
  lineClamp = 3,
  previewLength = CAPTION_PREVIEW_LENGTH,
  className,
}: ExpandableTextProps) {
  const [expanded, setExpanded] = useState(false);
  const isLongText = text.length > previewLength;

  return (
    <div className={className}>
      <Text
        size={size}
        c={color}
        lineClamp={expanded ? undefined : lineClamp}
        style={{ whiteSpace: "pre-wrap", overflowWrap: "anywhere" }}
      >
        {text}
      </Text>
      {isLongText && (
        <Button
          variant="subtle"
          color="vibe-purple"
          size="compact-sm"
          px={0}
          mt={6}
          onClick={(event) => {
            event.stopPropagation();
            setExpanded((current) => !current);
          }}
        >
          {expanded ? "Ler menos" : "Ler mais"}
        </Button>
      )}
    </div>
  );
}

export function AlbumDetail({ albumId }: AlbumDetailProps) {
  const navigate = useNavigate();
  const { data: album } = useAlbum(albumId);
  const [activePage, setPage] = useState(1);
  const pageSize = 30;

  const [lightboxIndex, setLightboxIndex] = useState<number | null>(null);
  const openLightbox = useCallback((index: number) => {
    setLightboxIndex(index);
  }, []);

  const closeLightbox = useCallback(() => {
    setLightboxIndex(null);
  }, []);

  const goToPrev = useCallback(() => {
    setLightboxIndex((prev) =>
      prev !== null && prev > 0 ? prev - 1 : prev,
    );
  }, []);

  const formattedDate = new Date(album.createdAt).toLocaleDateString("pt-BR", {
    day: "2-digit",
    month: "long",
    year: "numeric",
  });

  const coverSrc =
    album.coverPhotoUrl ||
    "https://placehold.co/1200x400/1A1A1A/E3BFF7?text=Álbum";

  return (
    <Container size="xl" py="xl">
      <div className={classes.heroBanner}>
        <img src={coverSrc} alt={album.title} />
        <div className={classes.heroContent}>
          <Button
            variant="subtle"
            color="gray"
            leftSection={<IconArrowLeft size={16} />}
            px={0}
            mb="sm"
            onClick={() => navigate({ to: "/galeria" })}
          >
            Voltar à Galeria
          </Button>
          <div className={classes.heroLayout}>
            <div className={classes.heroTextBlock}>
              <Title order={1} c="white">
                {album.title}
              </Title>
            </div>
            <Group gap="sm" className={classes.heroMeta} justify="flex-start">
              <Badge
                variant="light"
                color="vibe-purple"
                size="lg"
                leftSection={<IconCalendar size={14} />}
              >
                {formattedDate}
              </Badge>
              {album.externalLinkUrl && (
                <Button
                  component="a"
                  href={album.externalLinkUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  variant="light"
                  color="vibe-purple"
                  size="xs"
                  rightSection={<IconExternalLink size={14} />}
                >
                  Ver Externo
                </Button>
              )}
            </Group>
          </div>
        </div>
      </div>

      {album.description && (
        <div className={classes.descriptionSection}>
          <Text c="dimmed" size="sm" tt="uppercase" fw={700} mb={8}>
            Sobre este álbum
          </Text>
          <ExpandableText
            text={album.description}
            color="white"
            lineClamp={3}
            previewLength={200}
            size="md"
          />
        </div>
      )}

      <Suspense
        fallback={
          <div className={classes.galleryShell}>
            <div className={classes.galleryLoading}>
              <div className={classes.loadingLine} />
              <div className={classes.loadingLineShort} />
            </div>
          </div>
        }
      >
        <AlbumPhotosSection
          albumId={albumId}
          albumTitle={album.title}
          activePage={activePage}
          pageSize={pageSize}
          lightboxIndex={lightboxIndex}
          onPageChange={setPage}
          onOpenLightbox={openLightbox}
          onCloseLightbox={closeLightbox}
          onPrev={goToPrev}
          onNextIndexChange={setLightboxIndex}
        />
      </Suspense>
    </Container>
  );
}

interface AlbumPhotosSectionProps {
  albumId: string;
  albumTitle: string;
  activePage: number;
  pageSize: number;
  lightboxIndex: number | null;
  onPageChange: (page: number) => void;
  onOpenLightbox: (index: number) => void;
  onCloseLightbox: () => void;
  onPrev: () => void;
  onNextIndexChange: Dispatch<SetStateAction<number | null>>;
}

function AlbumPhotosSection({
  albumId,
  albumTitle,
  activePage,
  pageSize,
  lightboxIndex,
  onPageChange,
  onOpenLightbox,
  onCloseLightbox,
  onPrev,
  onNextIndexChange,
}: AlbumPhotosSectionProps) {
  const { data: photosData } = useAlbumPhotos(albumId, activePage - 1, pageSize);
  const photos = photosData.content;

  const goToNext = useCallback(() => {
    onNextIndexChange((prev) =>
      prev !== null && prev < photos.length - 1 ? prev + 1 : prev,
    );
  }, [onNextIndexChange, photos.length]);

  useEffect(() => {
    if (lightboxIndex === null) return;

    const previousBodyOverflow = document.body.style.overflow;

    const handleKeyDown = (e: KeyboardEvent) => {
      switch (e.key) {
        case "Escape":
          onCloseLightbox();
          break;
        case "ArrowLeft":
          onPrev();
          break;
        case "ArrowRight":
          goToNext();
          break;
      }
    };

    document.addEventListener("keydown", handleKeyDown);
    document.body.style.overflow = "hidden";

    return () => {
      document.removeEventListener("keydown", handleKeyDown);
      document.body.style.overflow = previousBodyOverflow;
    };
  }, [goToNext, lightboxIndex, onCloseLightbox, onPrev]);

  const currentPhoto: PhotoViewResponse | null =
    lightboxIndex !== null ? photos[lightboxIndex] ?? null : null;

  if (photos.length === 0) {
    return (
      <div className={classes.emptyState}>
        <Text c="white" fw={700} size="lg">
          Este album ainda esta em preparacao.
        </Text>
        <Text c="dimmed" mt="sm">
          Em breve novas imagens de {albumTitle.toLowerCase()} serao adicionadas aqui.
        </Text>
      </div>
    );
  }

  return (
    <>
      <div className={classes.galleryShell}>
        <div className={classes.galleryIntro}>
          <Text c="dimmed" size="sm" tt="uppercase" fw={700}>
            Sequencia fotografica
          </Text>
          <Title order={3} c="white" mt={4}>
            Frames que preservam o ritmo da comunidade
          </Title>
        </div>

        <div className={classes.gallery}>
          {photos.map((photo, index) => (
            <div
              key={photo.id}
              className={classes.photoItem}
              onClick={() => onOpenLightbox(index)}
              role="button"
              tabIndex={0}
              onKeyDown={(e) => {
                if (e.key === "Enter" || e.key === " ") onOpenLightbox(index);
              }}
            >
              <div className={classes.photoFrame}>
                <img src={photo.url} alt={photo.caption || albumTitle} loading="lazy" />
              </div>
              <ActionIcon
                className={classes.expandIcon}
                variant="filled"
                color="dark"
                size="sm"
                radius="xl"
              >
                <IconMaximize size={14} />
              </ActionIcon>
              {photo.caption && (
                <div className={classes.captionPanel} onClick={(event) => event.stopPropagation()}>
                  <ExpandableText text={photo.caption} color="dimmed" />
                </div>
              )}
            </div>
          ))}
        </div>

        {photosData.page.totalPages > 1 && (
          <Group justify="center" mt="xl" pt="xl">
            <Pagination
              total={photosData.page.totalPages}
              value={activePage}
              onChange={onPageChange}
              color="vibe-purple"
              radius="md"
              withEdges
            />
          </Group>
        )}
      </div>

      {lightboxIndex !== null && currentPhoto && (
        <div
          className={classes.lightboxOverlay}
          onClick={onCloseLightbox}
          role="dialog"
          aria-modal="true"
          aria-label="Visualizador de foto"
        >
          <div className={classes.lightboxCounter}>
            <Text size="sm" c="white" fw={600}>
              {lightboxIndex + 1} / {photos.length}
            </Text>
          </div>

          <ActionIcon
            className={classes.lightboxClose}
            variant="filled"
            color="dark"
            size="lg"
            radius="xl"
            onClick={(e) => {
              e.stopPropagation();
              onCloseLightbox();
            }}
          >
            <IconX size={18} />
          </ActionIcon>

          {lightboxIndex > 0 && (
            <ActionIcon
              className={`${classes.lightboxNav} ${classes.lightboxNavPrev}`}
              variant="filled"
              color="dark"
              size="xl"
              radius="xl"
              onClick={(e) => {
                e.stopPropagation();
                onPrev();
              }}
            >
              <IconChevronLeft size={24} />
            </ActionIcon>
          )}

          {lightboxIndex < photos.length - 1 && (
            <ActionIcon
              className={`${classes.lightboxNav} ${classes.lightboxNavNext}`}
              variant="filled"
              color="dark"
              size="xl"
              radius="xl"
              onClick={(e) => {
                e.stopPropagation();
                goToNext();
              }}
            >
              <IconChevronRight size={24} />
            </ActionIcon>
          )}

          <img
            key={currentPhoto.id}
            src={currentPhoto.url}
            alt={currentPhoto.caption || "Foto"}
            className={classes.lightboxImage}
            onClick={(e) => e.stopPropagation()}
          />

          {currentPhoto.caption && (
            <div className={classes.lightboxCaption}>
              <ExpandableText key={currentPhoto.id} text={currentPhoto.caption} />
            </div>
          )}
        </div>
      )}
    </>
  );
}
