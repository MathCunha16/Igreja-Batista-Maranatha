import { createLazyFileRoute, useNavigate } from "@tanstack/react-router";
import { Suspense, useState } from "react";
import {
  Title,
  Group,
  Button,
  Paper,
  TextInput,
  Textarea,
  FileInput,
  Stack,
  Center,
  Loader,
  Select,
  Image,
} from "@mantine/core";
import { useForm } from "@mantine/form";
import { IconArrowLeft, IconUpload } from "@tabler/icons-react";
import {
  useMutation,
  useQueryClient,
  useSuspenseQuery,
} from "@tanstack/react-query";
import { albumsApi } from "@/features/albums/api/albumsApi";
import { notifications } from "@mantine/notifications";
import type { CreateAlbumRequest } from "@/features/albums/types";
import { ImageCropperModal } from "@/components/ImageCropperModal";
import { AlbumAssociationSelect } from "./-AlbumAssociationSelect";

export const Route = createLazyFileRoute("/admin/galeria/$albumId/editar")(
  { component: AdminEditarAlbumPage },
);

function AdminEditarAlbumPage() {
  const { albumId } = Route.useParams();

  return (
    <Suspense
      fallback={
        <Center py="xl">
          <Loader color="vibe-purple" />
        </Center>
      }
    >
      <EditAlbumForm albumId={albumId} />
    </Suspense>
  );
}

function EditAlbumForm({ albumId }: { albumId: string }) {
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const { data: album } = useSuspenseQuery({
    queryKey: ["albums", albumId],
    queryFn: () => albumsApi.getById(albumId),
  });

  const [cropperOpened, setCropperOpened] = useState(false);
  const [imageToCrop, setImageToCrop] = useState<string | null>(null);
  const [originalFileName, setOriginalFileName] = useState("");

  const initialAssociation = album.cultoId
    ? "culto"
    : album.eventId
      ? "event"
      : null;

  const [associationType, setAssociationType] = useState<string | null>(
    initialAssociation,
  );

  const form = useForm({
    initialValues: {
      title: album.title,
      description: album.description || "",
      externalLinkUrl: album.externalLinkUrl || "",
      cultoId: album.cultoId || "",
      eventId: album.eventId || "",
      file: null as File | null,
    },
    validate: {
      title: (value) =>
        value.length < 3
          ? "O título deve ter no mínimo 3 caracteres"
          : null,
    },
  });

  const updateMutation = useMutation({
    mutationFn: (values: typeof form.values) => {
      const payload: CreateAlbumRequest = {
        title: values.title,
        description: values.description || undefined,
        externalLinkUrl: values.externalLinkUrl || undefined,
        cultoId:
          associationType === "culto" && values.cultoId
            ? values.cultoId
            : undefined,
        eventId:
          associationType === "event" && values.eventId
            ? values.eventId
            : undefined,
      };

      return albumsApi.update(albumId, payload, values.file || undefined);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["albums"] });
      notifications.show({
        title: "Sucesso",
        message: "Álbum atualizado com sucesso!",
        color: "green",
      });
      navigate({ to: "/admin/galeria" });
    },
    onError: (error: Error & { message?: string }) => {
      notifications.show({
        title: "Erro ao atualizar álbum",
        message: error?.message || "Verifique os dados e tente novamente.",
        color: "red",
      });
    },
  });

  const handleFileChange = (file: File | null) => {
    if (file) {
      const reader = new FileReader();
      reader.onload = (e) => {
        setImageToCrop(e.target?.result as string);
        setOriginalFileName(file.name);
        setCropperOpened(true);
      };
      reader.readAsDataURL(file);
    } else {
      form.setFieldValue("file", null);
    }
  };

  const handleCropComplete = (croppedFile: File) => {
    form.setFieldValue("file", croppedFile);
  };

  return (
    <div style={{ maxWidth: 800 }}>
      <Group mb="xl">
        <Button
          variant="subtle"
          color="gray"
          leftSection={<IconArrowLeft size={16} />}
          px={0}
          onClick={() => navigate({ to: "/admin/galeria" })}
        >
          Voltar
        </Button>
        <Title order={2} c="white">
          Editar Álbum
        </Title>
      </Group>

      {album.coverPhotoUrl && (
        <Paper
          p="sm"
          mb="md"
          radius="md"
          bg="dark.7"
          withBorder
          style={{ borderColor: "var(--mantine-color-dark-6)" }}
        >
          <Image
            src={album.coverPhotoUrl}
            alt="Capa atual"
            h={180}
            radius="md"
            fit="cover"
          />
        </Paper>
      )}

      <Paper
        p="xl"
        radius="md"
        withBorder
        bg="dark.7"
        style={{ borderColor: "var(--mantine-color-dark-6)" }}
      >
        <form
          onSubmit={form.onSubmit((values) => updateMutation.mutate(values))}
        >
          <Stack gap="md">
            <TextInput
              required
              label="Título do Álbum"
              placeholder="Ex: Culto de Celebração — Maio 2026"
              {...form.getInputProps("title")}
            />

            <Textarea
              label="Descrição (Opcional)"
              placeholder="Descreva o conteúdo do álbum"
              autosize
              minRows={3}
              {...form.getInputProps("description")}
            />

            <TextInput
              label="Link Externo (Opcional)"
              placeholder="https://photos.google.com/..."
              {...form.getInputProps("externalLinkUrl")}
            />

            <Select
              label="Associar a (Opcional)"
              placeholder="Selecione o tipo"
              data={[
                { value: "culto", label: "Culto" },
                { value: "event", label: "Evento" },
              ]}
              value={associationType}
              onChange={setAssociationType}
              clearable
            />

            <AlbumAssociationSelect
              associationType={associationType}
              cultoId={form.values.cultoId}
              eventId={form.values.eventId}
              onCultoChange={(value) => form.setFieldValue("cultoId", value)}
              onEventChange={(value) => form.setFieldValue("eventId", value)}
            />

            <FileInput
              label="Nova Foto de Capa (Opcional)"
              placeholder="Selecione para substituir a capa atual"
              leftSection={<IconUpload size={16} />}
              accept="image/png,image/jpeg"
              clearable
              value={form.values.file}
              onChange={handleFileChange}
              error={form.errors.file}
            />

            <Group justify="flex-end" mt="xl">
              <Button
                type="submit"
                color="vibe-purple"
                loading={updateMutation.isPending}
              >
                Salvar Alterações
              </Button>
            </Group>
          </Stack>
        </form>
      </Paper>

      {imageToCrop && (
        <ImageCropperModal
          opened={cropperOpened}
          onClose={() => setCropperOpened(false)}
          imageSrc={imageToCrop}
          fileName={originalFileName}
          title="Ajustar nova capa do álbum"
          onCropComplete={handleCropComplete}
        />
      )}
    </div>
  );
}
