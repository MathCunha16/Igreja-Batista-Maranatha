import { createLazyFileRoute } from '@tanstack/react-router';
import { lazy, Suspense, useCallback, useState } from 'react';
import {
  Title, Group, Button, Center, Loader, Text,
} from '@mantine/core';
import { useDisclosure } from '@mantine/hooks';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { notifications } from '@mantine/notifications';
import { IconPlus, IconBell } from '@tabler/icons-react';
import { noticesApi } from '@/features/notices/api/noticesApi';
import { NoticeFormModal } from '@/features/notices/components/NoticeFormModal';
import type { NoticeViewResponse } from '@/features/notices/types';

export const Route = createLazyFileRoute('/admin/avisos/')({
  component: AdminAvisosPage,
});

const NoticesFeed = lazy(() =>
  import('@/features/notices/components/NoticesFeed').then((m) => ({
    default: m.NoticesFeed,
  }))
);

// Simple confirm modal reusing Mantine Modal
const ConfirmDeleteModal = lazy(() =>
  import('@/features/notices/components/ConfirmDeleteModal').then((m) => ({
    default: m.ConfirmDeleteModal,
  }))
);

function AdminAvisosPage() {
  const queryClient = useQueryClient();
  const [formOpened, { open: openForm, close: closeForm }] = useDisclosure(false);
  const [editingNotice, setEditingNotice] = useState<NoticeViewResponse | null>(null);
  const [deletingNotice, setDeletingNotice] = useState<NoticeViewResponse | null>(null);

  const handleEdit = useCallback((notice: NoticeViewResponse) => {
    setEditingNotice(notice);
    openForm();
  }, [openForm]);

  const handleCloseForm = useCallback(() => {
    closeForm();
    setTimeout(() => setEditingNotice(null), 200); // wait for modal close animation
  }, [closeForm]);

  const deleteMutation = useMutation({
    mutationFn: (id: string) => noticesApi.delete(id),
    onSuccess: () => {
      notifications.show({ title: 'Aviso removido', message: 'O aviso foi excluído.', color: 'green' });
      queryClient.invalidateQueries({ queryKey: ['notices'] });
      setDeletingNotice(null);
    },
    onError: () => {
      notifications.show({ title: 'Erro', message: 'Não foi possível excluir o aviso.', color: 'red' });
    },
  });

  const handleDeleteConfirm = useCallback(() => {
    if (deletingNotice) deleteMutation.mutate(deletingNotice.id);
  }, [deletingNotice, deleteMutation]);

  return (
    <>
      <Group justify="space-between" mb="xl">
        <Group gap="sm">
          <IconBell size={28} color="var(--mantine-color-vibe-purple-4)" />
          <Title order={2} c="white">Avisos</Title>
        </Group>
        <Button
          leftSection={<IconPlus size={16} />}
          color="vibe-purple"
          onClick={openForm}
        >
          Novo Aviso
        </Button>
      </Group>

      <Suspense fallback={<Center py="xl"><Loader color="vibe-purple" /></Center>}>
        <NoticesFeed
          isAdmin={true}
          onEdit={handleEdit}
          onDelete={(n) => setDeletingNotice(n)}
        />
      </Suspense>

      {/* Create / Edit modal */}
      <NoticeFormModal
        opened={formOpened}
        onClose={handleCloseForm}
        notice={editingNotice}
      />

      {/* Delete confirmation */}
      <Suspense fallback={null}>
        {deletingNotice && (
          <ConfirmDeleteModal
            opened={!!deletingNotice}
            title={deletingNotice.title}
            onClose={() => setDeletingNotice(null)}
            onConfirm={handleDeleteConfirm}
            loading={deleteMutation.isPending}
          />
        )}
      </Suspense>
    </>
  );
}
