import { createLazyFileRoute, useNavigate } from "@tanstack/react-router";
import { useState } from "react";
import {
  Title,
  Group,
  Button,
  Paper,
  TextInput,
  Textarea,
  FileInput,
  Stack,
  Select,
} from "@mantine/core";
import { useForm } from "@mantine/form";
import { IconArrowLeft, IconUpload } from "@tabler/icons-react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { albumsApi } from "@/features/albums/api/albumsApi";
import { notifications } from "@mantine/notifications";
import type { CreateAlbumRequest } from "@/features/albums/types";
import { ImageCropperModal } from "@/components/ImageCropperModal";
import { AlbumAssociationSelect } from "./-AlbumAssociationSelect";

export const Route = createLazyFileRoute("/admin/galeria/novo")(
  { component: AdminGaleriaNovoPage },
);

function AdminGaleriaNovoPage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [cropperOpened, setCropperOpened] = useState(false);
  const [imageToCrop, setImageToCrop] = useState<string | null>(null);
  const [originalFileName, setOriginalFileName] = useState("");
  const [associationType, setAssociationType] = useState<string | null>(null);

  const form = useForm({
    initialValues: {
      title: "",
      description: "",
      externalLinkUrl: "",
      cultoId: "",
      eventId: "",
      file: null as File | null,
    },
    validate: {
      title: (value) =>
        value.length < 3
          ? "O título deve ter no mínimo 3 caracteres"
          : null,
      file: (value) => (!value ? "A foto de capa é obrigatória" : null),
    },
  });

  const createMutation = useMutation({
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

      return albumsApi.create(payload, values.file!);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["albums"] });
      notifications.show({
        title: "Sucesso",
        message: "Álbum criado com sucesso!",
        color: "green",
      });
      navigate({ to: "/admin/galeria" });
    },
    onError: (error: Error & { message?: string }) => {
      notifications.show({
        title: "Erro ao criar álbum",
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
          Novo Álbum
        </Title>
      </Group>

      <Paper
        p="xl"
        radius="md"
        withBorder
        bg="dark.7"
        style={{ borderColor: "var(--mantine-color-dark-6)" }}
      >
        <form
          onSubmit={form.onSubmit((values) => createMutation.mutate(values))}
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
              required
              label="Foto de Capa"
              placeholder="Clique para selecionar uma imagem"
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
                loading={createMutation.isPending}
              >
                Criar Álbum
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
          title="Ajustar capa do álbum"
          onCropComplete={handleCropComplete}
        />
      )}
    </div>
  );
}
