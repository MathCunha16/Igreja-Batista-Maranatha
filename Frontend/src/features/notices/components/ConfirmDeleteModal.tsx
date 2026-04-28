import { Modal, Text, Button, Group, Stack } from '@mantine/core';
import { IconAlertTriangle } from '@tabler/icons-react';

interface ConfirmDeleteModalProps {
  opened: boolean;
  title: string;
  onClose: () => void;
  onConfirm: () => void;
  loading?: boolean;
}

export function ConfirmDeleteModal({
  opened,
  title,
  onClose,
  onConfirm,
  loading = false,
}: ConfirmDeleteModalProps) {
  return (
    <Modal
      opened={opened}
      onClose={onClose}
      title={
        <Group gap="xs" c="red">
          <IconAlertTriangle size={20} />
          <Text fw={700}>Excluir aviso</Text>
        </Group>
      }
      centered
      size="sm"
      overlayProps={{ backgroundOpacity: 0.55, blur: 3 }}
    >
      <Stack gap="md">
        <Text size="sm">
          Você está prestes a excluir o aviso{' '}
          <Text span fw={600}>"{title}"</Text>.
          Essa ação <Text span fw={700}>não pode ser desfeita</Text>.
        </Text>
        <Group justify="flex-end">
          <Button variant="subtle" color="gray" onClick={onClose}>
            Cancelar
          </Button>
          <Button color="red" onClick={onConfirm} loading={loading}>
            Excluir
          </Button>
        </Group>
      </Stack>
    </Modal>
  );
}
