import { useMemo, useState } from "react";
import { Button, Group, Select, Text } from "@mantine/core";
import { useQuery } from "@tanstack/react-query";
import { cultosApi } from "@/features/cultos/api/cultosApi";
import { eventsApi } from "@/features/events/api/eventsApi";

interface AlbumAssociationSelectProps {
  associationType: string | null;
  cultoId: string;
  eventId: string;
  onCultoChange: (value: string) => void;
  onEventChange: (value: string) => void;
}

function buildOption(label: string, value: string) {
  return { label, value };
}

export function AlbumAssociationSelect({
  associationType,
  cultoId,
  eventId,
  onCultoChange,
  onEventChange,
}: AlbumAssociationSelectProps) {
  const [cultoPage, setCultoPage] = useState(0);
  const [eventPage, setEventPage] = useState(0);

  const { data: cultosData } = useQuery({
    queryKey: ["cultos", "album-association", cultoPage],
    queryFn: () => cultosApi.getAll(cultoPage, 10),
    enabled: associationType === "culto",
  });

  const { data: currentCulto } = useQuery({
    queryKey: ["cultos", "album-association", "selected", cultoId],
    queryFn: () => cultosApi.getById(cultoId),
    enabled: associationType === "culto" && Boolean(cultoId),
  });

  const { data: eventsData } = useQuery({
    queryKey: ["events", "album-association", eventPage],
    queryFn: () => eventsApi.getAll(eventPage, 10),
    enabled: associationType === "event",
  });

  const { data: currentEvent } = useQuery({
    queryKey: ["events", "album-association", "selected", eventId],
    queryFn: () => eventsApi.getById(eventId),
    enabled: associationType === "event" && Boolean(eventId),
  });

  const cultoOptions = useMemo(() => {
    const paged = (cultosData?.content ?? []).map((culto) =>
      buildOption(
        `${culto.title} — ${new Date(culto.date).toLocaleDateString("pt-BR")}`,
        culto.id,
      ),
    );

    if (
      currentCulto &&
      !paged.some((option) => option.value === currentCulto.id)
    ) {
      return [
        buildOption(
          `${currentCulto.title} — ${new Date(currentCulto.date).toLocaleDateString("pt-BR")}`,
          currentCulto.id,
        ),
        ...paged,
      ];
    }

    return paged;
  }, [cultosData?.content, currentCulto]);

  const eventOptions = useMemo(() => {
    const paged = (eventsData?.content ?? []).map((event) =>
      buildOption(
        `${event.title} — ${new Date(event.startDate).toLocaleDateString("pt-BR")}`,
        event.id,
      ),
    );

    if (
      currentEvent &&
      !paged.some((option) => option.value === currentEvent.id)
    ) {
      return [
        buildOption(
          `${currentEvent.title} — ${new Date(currentEvent.startDate).toLocaleDateString("pt-BR")}`,
          currentEvent.id,
        ),
        ...paged,
      ];
    }

    return paged;
  }, [currentEvent, eventsData?.content]);

  if (associationType === "culto") {
    return (
      <>
        <Select
          label="Culto"
          placeholder="Selecione o culto"
          data={cultoOptions}
          value={cultoId || null}
          onChange={(value) => onCultoChange(value || "")}
          clearable
        />
        <Group justify="space-between">
          <Button
            size="xs"
            variant="subtle"
            color="gray"
            disabled={cultoPage === 0}
            onClick={() => setCultoPage((current) => Math.max(0, current - 1))}
          >
            Anterior
          </Button>
          <Text c="dimmed" size="sm">
            Pagina {(cultosData?.page.number ?? cultoPage) + 1} de {Math.max(cultosData?.page.totalPages ?? 1, 1)}
          </Text>
          <Button
            size="xs"
            variant="subtle"
            color="gray"
            disabled={(cultosData?.page.number ?? 0) + 1 >= (cultosData?.page.totalPages ?? 1)}
            onClick={() => setCultoPage((current) => current + 1)}
          >
            Proxima
          </Button>
        </Group>
      </>
    );
  }

  if (associationType === "event") {
    return (
      <>
        <Select
          label="Evento"
          placeholder="Selecione o evento"
          data={eventOptions}
          value={eventId || null}
          onChange={(value) => onEventChange(value || "")}
          clearable
        />
        <Group justify="space-between">
          <Button
            size="xs"
            variant="subtle"
            color="gray"
            disabled={eventPage === 0}
            onClick={() => setEventPage((current) => Math.max(0, current - 1))}
          >
            Anterior
          </Button>
          <Text c="dimmed" size="sm">
            Pagina {(eventsData?.page.number ?? eventPage) + 1} de {Math.max(eventsData?.page.totalPages ?? 1, 1)}
          </Text>
          <Button
            size="xs"
            variant="subtle"
            color="gray"
            disabled={(eventsData?.page.number ?? 0) + 1 >= (eventsData?.page.totalPages ?? 1)}
            onClick={() => setEventPage((current) => current + 1)}
          >
            Proxima
          </Button>
        </Group>
      </>
    );
  }

  return null;
}
