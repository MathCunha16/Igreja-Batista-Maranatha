import { createLazyFileRoute, useNavigate } from "@tanstack/react-router";
import { useCallback, useMemo, useState } from "react";
import {
  ActionIcon,
  Alert,
  Badge,
  Button,
  Card,
  Divider,
  FileButton,
  Group,
  Image,
  Loader,
  Modal,
  Paper,
  Progress,
  ScrollArea,
  SimpleGrid,
  Stack,
  Tabs,
  Text,
  TextInput,
  Textarea,
  Title,
} from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import {
  IconArrowLeft,
  IconBrandGoogle,
  IconCalendar,
  IconCheck,
  IconEdit,
  IconExternalLink,
  IconPhoto,
  IconPhotoPlus,
  IconTrash,
  IconUpload,
  IconX,
} from "@tabler/icons-react";
import { notifications } from "@mantine/notifications";
import { useMutation, useQueryClient, useSuspenseQuery } from "@tanstack/react-query";
import { albumsApi } from "@/features/albums/api/albumsApi";
import { useAlbumPhotos } from "@/features/albums/hooks/useAlbums";
import { usePhotoImportSse } from "@/features/albums/hooks/usePhotoImportSse";
import type { CreatePhotoRequest, PhotoViewResponse } from "@/features/albums/types";

interface PendingPhotoItem {
  id: string;
  file: File;
  previewUrl: string;
  caption: string;
}

interface UploadProgressState {
  total: number;
  completed: number;
  successful: number;
  failed: Array<{ index: number; fileName: string; message: string }>;
  currentFileName: string | null;
}

function PublishedPhotoCard({
  albumId,
  albumTitle,
  photo,
  onRequestDelete,
}: {
  albumId: string;
  albumTitle: string;
  photo: PhotoViewResponse;
  onRequestDelete: (photo: PhotoViewResponse) => void;
}) {
  const queryClient = useQueryClient();
  const [caption, setCaption] = useState(photo.caption || "");
  const [prevPhoto, setPrevPhoto] = useState(photo);

  if (photo.id !== prevPhoto.id || photo.caption !== prevPhoto.caption) {
    setPrevPhoto(photo);
    setCaption(photo.caption || "");
  }

  const updateCaptionMutation = useMutation({
    mutationFn: () =>
      albumsApi.updatePhotoCaption(photo.id, {
        caption: caption.trim() || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["albums", albumId, "photos"] });
      notifications.show({
        title: "Legenda atualizada",
        message: "A legenda da foto foi salva com sucesso.",
        color: "green",
      });
    },
    onError: (error: Error) => {
      notifications.show({
        title: "Erro ao salvar legenda",
        message: error.message || "Não foi possível atualizar a legenda.",
        color: "red",
      });
    },
  });

  return (
    <Card radius="lg" bg="dark.7" withBorder padding="xs">
      <Card.Section>
        <Image src={photo.url} alt={photo.caption || albumTitle} h={180} fit="cover" />
      </Card.Section>

      <Stack gap="sm" mt="sm">
        <Textarea
          label="Legenda"
          placeholder="Escreva uma legenda opcional"
          value={caption}
          onChange={(event) => setCaption(event.currentTarget.value)}
          autosize
          minRows={2}
          maxRows={5}
        />

        <Group justify="space-between" align="center">
          <Text c="dimmed" size="xs">
            {new Date(photo.createdAt).toLocaleDateString("pt-BR")}
          </Text>

          <Group gap="xs">
            <Button
              size="xs"
              variant="light"
              color="vibe-purple"
              loading={updateCaptionMutation.isPending}
              onClick={() => updateCaptionMutation.mutate()}
            >
              Salvar legenda
            </Button>
            <Button
              size="xs"
              variant="subtle"
              color="red"
              onClick={() => onRequestDelete(photo)}
            >
              Excluir
            </Button>
          </Group>
        </Group>
      </Stack>
    </Card>
  );
}

export const Route = createLazyFileRoute("/admin/galeria/$albumId/fotos")({
  component: AdminAlbumPhotosPage,
});

export function AdminAlbumPhotosPage() {
  const { albumId } = Route.useParams();

  return <AlbumPhotosManager albumId={albumId} />;
}

function AlbumPhotosManager({ albumId }: { albumId: string }) {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { data: album } = useSuspenseQuery({
    queryKey: ["albums", albumId],
    queryFn: () => albumsApi.getById(albumId),
  });

  const { data: photosData } = useAlbumPhotos(albumId, 0, 100);

  const [pendingPhotos, setPendingPhotos] = useState<PendingPhotoItem[]>([]);
  const [confirmOpened, { open: openConfirm, close: closeConfirm }] =
    useDisclosure(false);
  const [deleteModalOpened, { open: openDeleteModal, close: closeDeleteModal }] =
    useDisclosure(false);
  const [deleteAlbumModalOpened, { open: openDeleteAlbumModal, close: closeDeleteAlbumModal }] =
    useDisclosure(false);
  const [uploadProgress, setUploadProgress] = useState<UploadProgressState | null>(
    null,
  );
  const [photoToDelete, setPhotoToDelete] = useState<PhotoViewResponse | null>(null);

  const [activeTab, setActiveTab] = useState<string>("manual");
  const [googlePhotosUrl, setGooglePhotosUrl] = useState("");
  const [isImporting, setIsImporting] = useState(false);
  const [importStatus, setImportStatus] = useState<"idle" | "processing" | "success" | "error">("idle");

  const handleImportFinished = useCallback((status: string, errorMessage?: string | null) => {
    setIsImporting(false);
    
    queryClient.invalidateQueries({ queryKey: ["albums", albumId, "photos"] });
    queryClient.invalidateQueries({ queryKey: ["albums", albumId] });

    const isSuccess = ["SUCCESS", "COMPLETED", "FINISHED"].includes(status.toUpperCase());
    
    if (isSuccess) {
      setImportStatus("success");
      setGooglePhotosUrl("");
      notifications.show({
        title: "Importação concluída!",
        message: "As fotos do Google Photos foram importadas com sucesso.",
        color: "green",
      });
    } else {
      setImportStatus("error");
      notifications.show({
        title: "Erro na importação",
        message: errorMessage || "Ocorreu uma falha ao importar fotos do Google Photos.",
        color: "red",
      });
    }
  }, [albumId, queryClient]);

  const { reconnect } = usePhotoImportSse(albumId, handleImportFinished);

  const importMutation = useMutation({
    mutationFn: () => albumsApi.importGooglePhotos(albumId, { googlePhotosUrl }),
    onSuccess: () => {
      setIsImporting(true);
      setImportStatus("processing");
      reconnect();
      notifications.show({
        title: "Importação iniciada",
        message: "Processo iniciado. Por favor, permaneça nesta página até ser notificado de que o envio foi concluído.",
        color: "blue",
        autoClose: 10000,
      });
    },
    onError: (error: Error) => {
      setIsImporting(false);
      setImportStatus("error");
      notifications.show({
        title: "Erro ao iniciar importação",
        message: error.message || "Verifique o link e tente novamente.",
        color: "red",
      });
    },
  });

  const isValidGooglePhotosUrl = useMemo(() => {
    if (!googlePhotosUrl) return false;
    try {
      const urlObj = new URL(googlePhotosUrl);
      return urlObj.hostname === "photos.app.goo.gl" || urlObj.hostname.endsWith("photos.google.com");
    } catch {
      return false;
    }
  }, [googlePhotosUrl]);


  const revokePreview = useCallback((previewUrl: string) => {
    URL.revokeObjectURL(previewUrl);
  }, []);

  const clearPendingPhotos = useCallback(() => {
    setPendingPhotos((current) => {
      current.forEach((item) => revokePreview(item.previewUrl));
      return [];
    });
  }, [revokePreview]);

  const appendFiles = useCallback(
    (files: File[]) => {
      const imageFiles = files.filter((file) => file.type.startsWith("image/"));

      if (imageFiles.length !== files.length) {
        notifications.show({
          title: "Alguns arquivos foram ignorados",
          message: "Somente imagens JPG e PNG podem ser adicionadas ao álbum.",
          color: "yellow",
        });
      }

      if (imageFiles.length === 0) {
        return;
      }

      setPendingPhotos((current) => [
        ...current,
        ...imageFiles.map((file) => ({
          id: `${file.name}-${file.size}-${file.lastModified}-${Math.random().toString(36).slice(2, 10)}`,
          file,
          previewUrl: URL.createObjectURL(file),
          caption: "",
        })),
      ]);
    },
    [],
  );

  const updateCaption = useCallback((id: string, caption: string) => {
    setPendingPhotos((current) =>
      current.map((item) => (item.id === id ? { ...item, caption } : item)),
    );
  }, []);

  const removePendingPhoto = useCallback(
    (id: string) => {
      setPendingPhotos((current) => {
        const target = current.find((item) => item.id === id);
        if (target) {
          revokePreview(target.previewUrl);
        }

        return current.filter((item) => item.id !== id);
      });
    },
    [revokePreview],
  );

  const uploadMutation = useMutation({
    mutationFn: async () => {
      const payload = pendingPhotos.map((item) => ({
        file: item.file,
        request: item.caption.trim()
          ? ({ caption: item.caption.trim() } satisfies CreatePhotoRequest)
          : undefined,
      }));

      setUploadProgress({
        total: payload.length,
        completed: 0,
        successful: 0,
        failed: [],
        currentFileName: payload[0]?.file.name ?? null,
      });

      return albumsApi.addPhotosSequentially(albumId, payload, (progress) => {
        setUploadProgress((current) => {
          if (!current) return current;

          const nextCompleted = progress.index + 1;
          const nextFailed =
            progress.status === "error" && progress.error
              ? [
                  ...current.failed,
                  {
                    index: progress.index,
                    fileName: progress.fileName,
                    message: progress.error.message,
                  },
                ]
              : current.failed;

          return {
            total: current.total,
            completed: nextCompleted,
            successful:
              progress.status === "success"
                ? current.successful + 1
                : current.successful,
            failed: nextFailed,
            currentFileName:
              nextCompleted < current.total
                ? payload[nextCompleted]?.file.name ?? null
                : null,
          };
        });
      });
    },
    onSuccess: ({ successful, failed }) => {
      queryClient.invalidateQueries({ queryKey: ["albums", albumId, "photos"] });
      queryClient.invalidateQueries({ queryKey: ["albums", albumId] });

      if (successful.length > 0 && failed.length === 0) {
        notifications.show({
          title: "Envio concluído",
          message: `${successful.length} foto(s) adicionada(s) com sucesso ao álbum.`,
          color: "green",
        });
      }

      if (successful.length > 0 && failed.length > 0) {
        notifications.show({
          title: "Envio concluído com avisos",
          message: `${successful.length} foto(s) enviada(s) e ${failed.length} falharam. Veja a lista para corrigir apenas o necessário.`,
          color: "yellow",
        });
      }

      if (successful.length === 0 && failed.length > 0) {
        notifications.show({
          title: "Nenhuma foto foi enviada",
          message: "Todas as tentativas falharam. Revise os arquivos e tente novamente.",
          color: "red",
        });
      }

      if (successful.length > 0) {
        clearPendingPhotos();
        closeConfirm();
      }
    },
    onError: (error: Error) => {
      notifications.show({
        title: "Falha ao iniciar o envio",
        message: error.message || "Não foi possível processar as fotos selecionadas.",
        color: "red",
      });
    },
  });

  const progressPercent = useMemo(() => {
    if (!uploadProgress || uploadProgress.total === 0) {
      return 0;
    }

    return Math.round((uploadProgress.completed / uploadProgress.total) * 100);
  }, [uploadProgress]);

  const deletePhotoMutation = useMutation({
    mutationFn: () => albumsApi.deletePhoto(photoToDelete!.id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["albums", albumId, "photos"] });
      notifications.show({
        title: "Foto removida",
        message: "A foto foi excluída do álbum.",
        color: "green",
      });
      closeDeleteModal();
      setPhotoToDelete(null);
    },
    onError: (error: Error) => {
      notifications.show({
        title: "Erro ao excluir foto",
        message: error.message || "Não foi possível excluir a foto.",
        color: "red",
      });
    },
  });

  const handleDeletePhotoRequest = useCallback(
    (photo: PhotoViewResponse) => {
      setPhotoToDelete(photo);
      openDeleteModal();
    },
    [openDeleteModal],
  );

  const handleDeleteModalClose = useCallback(() => {
    closeDeleteModal();
    setPhotoToDelete(null);
  }, [closeDeleteModal]);

  const deleteAlbumMutation = useMutation({
    mutationFn: () => albumsApi.delete(albumId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["albums"] });
      notifications.show({
        title: "Álbum removido",
        message: "O álbum foi excluído com sucesso.",
        color: "green",
      });
      navigate({ to: "/admin/galeria" });
    },
    onError: (error: Error) => {
      notifications.show({
        title: "Erro ao excluir álbum",
        message: error.message || "Não foi possível excluir o álbum.",
        color: "red",
      });
    },
  });

  return (
    <Stack gap="xl">
      <Group justify="space-between" align="flex-start">
        <div>
          <Button
            variant="subtle"
            color="gray"
            leftSection={<IconArrowLeft size={16} />}
            px={0}
            onClick={() => navigate({ to: "/admin/galeria" })}
          >
            Voltar aos álbuns
          </Button>
          <Title order={2} c="white" mt="xs">
            Detalhes do álbum
          </Title>
          <Text c="dimmed" mt={6} maw={720}>
            Veja as informações do álbum, ajuste o cadastro quando necessário e gerencie as fotos no mesmo fluxo.
          </Text>
        </div>

        <Group gap="sm">
          <Badge size="lg" variant="light" color="vibe-purple">
            {photosData.page.totalElements} foto(s) publicadas
          </Badge>
          <Button
            leftSection={<IconTrash size={16} />}
            color="red"
            variant="subtle"
            onClick={openDeleteAlbumModal}
          >
            Excluir álbum
          </Button>
          <Button
            leftSection={<IconEdit size={16} />}
            color="vibe-purple"
            variant="light"
            onClick={() =>
              navigate({
                to: "/admin/galeria/$albumId/editar",
                params: { albumId },
              })
            }
          >
            Editar álbum
          </Button>
        </Group>
      </Group>

      <Paper p="xl" radius="xl" bg="dark.7" withBorder>
        <Stack gap="lg">
          <SimpleGrid cols={{ base: 1, md: 2 }} spacing="lg">
            <Card radius="lg" bg="dark.6" withBorder padding="xs" style={{ alignSelf: "start" }}>
              <Card.Section>
                <Image
                  src={album.coverPhotoUrl || "https://placehold.co/1200x800/1A1A1A/E3BFF7?text=Album"}
                  alt={album.title}
                  h={260}
                  fit="cover"
                />
              </Card.Section>
            </Card>

            <Paper radius="lg" bg="dark.6" withBorder p="lg">
              <Stack gap="md">
                <div>
                  <Text c="dimmed" size="sm" tt="uppercase" fw={700}>
                    Informações do álbum
                  </Text>
                  <Title order={3} c="white" mt={6} style={{ overflowWrap: "anywhere" }}>
                    {album.title}
                  </Title>
                </div>

                <Group gap="sm" align="flex-start">
                  <IconCalendar size={18} color="var(--mantine-color-vibe-purple-4)" />
                  <div>
                    <Text size="xs" c="dimmed">
                      Publicado em
                    </Text>
                    <Text c="white" fw={500}>
                      {new Date(album.createdAt).toLocaleDateString("pt-BR")}
                    </Text>
                  </div>
                </Group>

                <div>
                  <Text size="xs" c="dimmed" mb={4}>
                    Descrição
                  </Text>
                  <Text c="white" style={{ whiteSpace: "pre-wrap", overflowWrap: "anywhere" }}>
                    {album.description || "Sem descrição cadastrada."}
                  </Text>
                </div>

                {album.externalLinkUrl && (
                  <Button
                    component="a"
                    href={album.externalLinkUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    variant="subtle"
                    color="gray"
                    justify="flex-start"
                    leftSection={<IconExternalLink size={16} />}
                  >
                    Abrir link externo
                  </Button>
                )}
              </Stack>
            </Paper>
          </SimpleGrid>

            <Tabs value={activeTab} onChange={(val) => val && setActiveTab(val)} color="vibe-purple" variant="outline" radius="lg">
              <Tabs.List mb="lg">
                <Tabs.Tab value="manual" leftSection={<IconPhoto size={16} />}>
                  Upload Manual
                </Tabs.Tab>
                <Tabs.Tab value="google" leftSection={<IconBrandGoogle size={16} />}>
                  Importar do Google Photos
                </Tabs.Tab>
              </Tabs.List>

              <Tabs.Panel value="manual">
                <Stack gap="lg">
                  <Group justify="space-between" align="center">
                    <FileButton
                      onChange={(files) => appendFiles(files ? (Array.isArray(files) ? files : [files]) : [])}
                      accept="image/png,image/jpeg"
                      multiple
                    >
                      {(props) => (
                        <Button
                          {...props}
                          leftSection={<IconPhotoPlus size={16} />}
                          color="vibe-purple"
                          radius="md"
                        >
                          Selecionar imagens
                        </Button>
                      )}
                    </FileButton>

                    <Group gap="sm">
                      {pendingPhotos.length > 0 && (
                        <Button variant="subtle" color="gray" onClick={clearPendingPhotos}>
                          Limpar seleção
                        </Button>
                      )}
                      <Button
                        leftSection={<IconUpload size={16} />}
                        color="vibe-purple"
                        disabled={pendingPhotos.length === 0}
                        onClick={openConfirm}
                      >
                        Confirmar envio ({pendingPhotos.length})
                      </Button>
                    </Group>
                  </Group>

                  {pendingPhotos.length === 0 ? (
                    <Paper p="xl" radius="lg" bg="dark.6" withBorder>
                      <Text c="dimmed" ta="center">
                        Nenhuma imagem selecionada ainda. Escolha as fotos para revisar antes do envio.
                      </Text>
                    </Paper>
                  ) : (
                    <SimpleGrid cols={{ base: 1, md: 2 }} spacing="lg">
                      {pendingPhotos.map((item, index) => (
                        <Card key={item.id} radius="lg" bg="dark.6" withBorder padding="md">
                          <Card.Section>
                            <Image src={item.previewUrl} alt={item.file.name} h={220} fit="cover" />
                          </Card.Section>

                          <Stack gap="sm" mt="md">
                            <Group justify="space-between" align="flex-start" wrap="nowrap">
                              <div>
                                <Text c="white" fw={600} lineClamp={1}>
                                  {index + 1}. {item.file.name}
                                </Text>
                                <Text c="dimmed" size="sm">
                                  {(item.file.size / 1024 / 1024).toFixed(2)} MB
                                </Text>
                              </div>
                              <ActionIcon
                                variant="subtle"
                                color="red"
                                aria-label={`Remover ${item.file.name}`}
                                onClick={() => removePendingPhoto(item.id)}
                              >
                                <IconTrash size={16} />
                              </ActionIcon>
                            </Group>

                            <TextInput
                              label="Legenda opcional"
                              placeholder="Ex: Momento da oração final"
                              value={item.caption}
                              onChange={(event) => updateCaption(item.id, event.currentTarget.value)}
                              maxLength={180}
                            />
                          </Stack>
                        </Card>
                      ))}
                    </SimpleGrid>
                  )}

                  {uploadProgress && (
                    <Paper p="md" radius="lg" bg="dark.6" withBorder>
                      <Stack gap="xs">
                        <Group justify="space-between">
                          <Text c="white" fw={600}>
                            Progresso do envio
                          </Text>
                          <Text c="dimmed" size="sm">
                            {uploadProgress.completed}/{uploadProgress.total}
                          </Text>
                        </Group>
                        <Progress value={progressPercent} color="vibe-purple" radius="xl" />
                        <Text c="dimmed" size="sm">
                          {uploadProgress.currentFileName
                            ? `Enviando agora: ${uploadProgress.currentFileName}`
                            : "Lote finalizado."}
                        </Text>

                        {uploadProgress.failed.length > 0 && (
                          <Stack gap={4} mt="xs">
                            {uploadProgress.failed.map((failure) => (
                              <Text key={`${failure.index}-${failure.fileName}`} c="red.3" size="sm">
                                {failure.fileName}: {failure.message}
                              </Text>
                            ))}
                          </Stack>
                        )}
                      </Stack>
                    </Paper>
                  )}
                </Stack>
              </Tabs.Panel>

              <Tabs.Panel value="google">
                <Stack gap="lg">
                  <Alert
                    title="Importação Automática via Google Photos"
                    color="vibe-purple"
                    variant="light"
                    radius="lg"
                    icon={<IconBrandGoogle size={20} />}
                  >
                    <Text size="sm">
                      Esta ferramenta permite povoar o álbum do site utilizando apenas o link de compartilhamento público de um álbum do Google Photos. O processo roda de forma assíncrona, e você deve permanecer nesta página para ser notificado da conclusão.
                    </Text>
                  </Alert>

                  <Group align="flex-end" wrap="nowrap">
                    <TextInput
                      style={{ flexGrow: 1 }}
                      label="Link do álbum do Google Photos"
                      placeholder="https://photos.app.goo.gl/... ou https://photos.google.com/share/..."
                      value={googlePhotosUrl}
                      onChange={(e) => setGooglePhotosUrl(e.currentTarget.value)}
                      disabled={isImporting}
                      error={
                        googlePhotosUrl && !isValidGooglePhotosUrl
                          ? "Por favor, insira um link válido do Google Photos (photos.app.goo.gl ou photos.google.com)"
                          : null
                      }
                    />
                    <Button
                      onClick={() => importMutation.mutate()}
                      disabled={!isValidGooglePhotosUrl || isImporting}
                      loading={importMutation.isPending}
                      color="vibe-purple"
                    >
                      Importar Fotos
                    </Button>
                  </Group>

                  {isImporting && (
                    <Paper p="xl" radius="lg" bg="dark.6" withBorder>
                      <Stack align="center" gap="md">
                        <Loader size="md" color="vibe-purple" />
                        <Text fw={600} c="white" ta="center">
                          Importação em andamento...
                        </Text>
                        <Text size="sm" c="dimmed" ta="center" maw={500}>
                          As fotos estão sendo baixadas e adicionadas ao álbum. Por favor, permaneça nesta página até que o processo seja concluído e você seja notificado.
                        </Text>
                        <Progress value={100} animated color="vibe-purple" w="100%" />
                      </Stack>
                    </Paper>
                  )}

                  {!isImporting && importStatus === "success" && (
                    <Alert title="Sucesso" color="green" radius="lg" variant="light" icon={<IconCheck size={20} />}>
                      <Text size="sm">
                        O último lote do Google Photos foi importado com sucesso! As fotos foram atualizadas abaixo.
                      </Text>
                    </Alert>
                  )}

                  {!isImporting && importStatus === "error" && (
                    <Alert title="Ocorreu um problema" color="red" radius="lg" variant="light" icon={<IconX size={20} />}>
                      <Text size="sm">
                        A importação falhou ou foi interrompida. Por favor, verifique o link do Google Photos e tente novamente.
                      </Text>
                    </Alert>
                  )}
                </Stack>
              </Tabs.Panel>
            </Tabs>
        </Stack>
      </Paper>

      <div>
        <Group justify="space-between" mb="md">
          <Title order={3} c="white">
            Fotos já publicadas
          </Title>
          {photosData.content.length > 0 && (
            <Text c="dimmed" size="sm">
              As fotos mais recentes ajudam a conferir se o lote entrou corretamente.
            </Text>
          )}
        </Group>

        {photosData.content.length === 0 ? (
          <Paper p="xl" radius="lg" bg="dark.7" withBorder>
            <Text c="dimmed" ta="center">
              Este álbum ainda não possui fotos publicadas.
            </Text>
          </Paper>
        ) : (
          <SimpleGrid cols={{ base: 1, xs: 2, md: 4 }} spacing="md">
            {photosData.content.map((photo) => (
              <PublishedPhotoCard
                key={photo.id}
                albumId={albumId}
                albumTitle={album.title}
                photo={photo}
                onRequestDelete={handleDeletePhotoRequest}
              />
            ))}
          </SimpleGrid>
        )}
      </div>

      <Modal
        opened={deleteAlbumModalOpened}
        onClose={closeDeleteAlbumModal}
        centered
        title="Excluir álbum"
      >
        <Stack gap="md">
          <Text c="gray.3" size="sm">
            Tem certeza de que deseja remover este álbum?
          </Text>

          <Alert color="red" title="Aviso importante" icon={<IconTrash size={16} />}>
            <Text size="sm">
              Esta ação é irreversível. Ao excluir o álbum, <strong>todas as fotos contidas nele também serão permanentemente deletadas</strong>.
            </Text>
          </Alert>

          <Card radius="md" bg="dark.6" withBorder padding="xs">
            <Card.Section>
              <Image
                src={album.coverPhotoUrl || "https://placehold.co/1200x800/1A1A1A/E3BFF7?text=Album"}
                alt={album.title}
                h={180}
                fit="cover"
              />
            </Card.Section>
            <Text c="white" fw={600} mt="sm">
              {album.title}
            </Text>
            <Text c="dimmed" size="sm" lineClamp={2}>
              {album.description || "Sem descrição cadastrada."}
            </Text>
          </Card>

          <Group justify="flex-end">
            <Button variant="subtle" color="gray" onClick={closeDeleteAlbumModal}>
              Cancelar
            </Button>
            <Button color="red" loading={deleteAlbumMutation.isPending} onClick={() => deleteAlbumMutation.mutate()}>
              Excluir álbum
            </Button>
          </Group>
        </Stack>
      </Modal>

      <Modal
        opened={deleteModalOpened}
        onClose={handleDeleteModalClose}
        centered
        title="Excluir foto"
      >
        <Stack gap="md">
          <Text c="dimmed">
            Deseja remover esta foto do álbum? Essa ação não pode ser desfeita.
          </Text>

          {photoToDelete && (
            <Card radius="md" bg="dark.6" withBorder padding="xs">
              <Card.Section>
                <Image src={photoToDelete.url} alt={photoToDelete.caption || album.title} h={180} fit="cover" />
              </Card.Section>
              <Text c="white" size="sm" mt="sm" lineClamp={2}>
                {photoToDelete.caption || "Sem legenda"}
              </Text>
            </Card>
          )}

          <Group justify="flex-end">
            <Button variant="subtle" color="gray" onClick={handleDeleteModalClose}>
              Cancelar
            </Button>
            <Button color="red" loading={deletePhotoMutation.isPending} onClick={() => deletePhotoMutation.mutate()}>
              Excluir foto
            </Button>
          </Group>
        </Stack>
      </Modal>

      <Modal
        opened={confirmOpened}
        onClose={closeConfirm}
        centered
        size="lg"
        title="Confirmar envio do lote"
        closeOnClickOutside={!uploadMutation.isPending}
        closeOnEscape={!uploadMutation.isPending}
      >
        <Stack gap="md">
          <Text c="dimmed">
            Revise a selecao antes de enviar. O sistema fara {pendingPhotos.length} chamada(s)
            separada(s) para a API, uma para cada imagem.
          </Text>

          <ScrollArea.Autosize mah={320}>
            <Stack gap="sm">
              {pendingPhotos.map((item, index) => (
                <Paper key={item.id} p="sm" radius="md" bg="dark.6" withBorder>
                  <Group justify="space-between" align="flex-start" wrap="nowrap">
                    <div>
                      <Text c="white" fw={600} lineClamp={1}>
                        {index + 1}. {item.file.name}
                      </Text>
                      <Text c="dimmed" size="sm">
                        {item.caption.trim() ? item.caption.trim() : "Sem legenda"}
                      </Text>
                    </div>
                    <Badge variant="light" color="gray">
                      {(item.file.size / 1024 / 1024).toFixed(2)} MB
                    </Badge>
                  </Group>
                </Paper>
              ))}
            </Stack>
          </ScrollArea.Autosize>

          {uploadMutation.isPending && uploadProgress && (
            <Paper p="md" radius="md" bg="dark.6" withBorder>
              <Stack gap="xs">
                <Group justify="space-between">
                  <Text c="white" fw={600}>
                    Enviando lote
                  </Text>
                  <Loader size="sm" color="vibe-purple" />
                </Group>
                <Progress value={progressPercent} color="vibe-purple" radius="xl" />
                <Text c="dimmed" size="sm">
                  {uploadProgress.currentFileName
                    ? `Processando ${uploadProgress.currentFileName}`
                    : "Finalizando resultados..."}
                </Text>
              </Stack>
            </Paper>
          )}

          {uploadProgress && uploadProgress.failed.length > 0 && (
            <Alert color="red" icon={<IconX size={16} />}>
              <Stack gap={4}>
                {uploadProgress.failed.map((failure) => (
                  <Text key={`${failure.index}-${failure.fileName}`} size="sm">
                    {failure.fileName}: {failure.message}
                  </Text>
                ))}
              </Stack>
            </Alert>
          )}

          {uploadProgress && uploadProgress.successful > 0 && !uploadMutation.isPending && (
            <Alert color="green" icon={<IconCheck size={16} />}>
              {uploadProgress.successful} foto(s) enviada(s) com sucesso.
            </Alert>
          )}

          <Divider />

          <Group justify="flex-end">
            <Button variant="subtle" color="gray" onClick={closeConfirm} disabled={uploadMutation.isPending}>
              Fechar
            </Button>
            <Button
              color="vibe-purple"
              leftSection={<IconUpload size={16} />}
              onClick={() => uploadMutation.mutate()}
              disabled={pendingPhotos.length === 0}
              loading={uploadMutation.isPending}
            >
              Enviar todas as fotos
            </Button>
          </Group>
        </Stack>
      </Modal>
    </Stack>
  );
}
