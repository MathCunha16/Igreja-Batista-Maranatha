import { useCallback, useState } from 'react';
import { Modal, Box, Button, Group, Text, Slider, Stack } from '@mantine/core';
import Cropper from 'react-easy-crop';
import type { Area } from 'react-easy-crop';
import { IconCheck, IconX } from '@tabler/icons-react';
import { getCroppedImg } from '@/utils/cropImage';

interface MinistryCropModalProps {
  opened: boolean;
  imageSrc: string;
  onClose: () => void;
  onConfirm: (file: File) => void;
  loading?: boolean;
}

export function MinistryCropModal({ opened, imageSrc, onClose, onConfirm, loading = false }: MinistryCropModalProps) {
  const [crop, setCrop] = useState({ x: 0, y: 0 });
  const [zoom, setZoom] = useState(1);
  const [croppedAreaPixels, setCroppedAreaPixels] = useState<Area | null>(null);

  const onCropComplete = useCallback((_: Area, areaPixels: Area) => {
    setCroppedAreaPixels(areaPixels);
  }, []);

  const handleConfirm = useCallback(async () => {
    if (!croppedAreaPixels) return;
    const file = await getCroppedImg(imageSrc, croppedAreaPixels, 'ministry-cover.jpg');
    onConfirm(file);
  }, [croppedAreaPixels, imageSrc, onConfirm]);

  return (
    <Modal
      opened={opened}
      onClose={onClose}
      title={<Text fw={700}>Ajustar Capa do Ministério</Text>}
      centered
      size="xl"
      overlayProps={{ backgroundOpacity: 0.6, blur: 4 }}
    >
      <Stack gap="md">
        {/* Rectangular crop area 16:9 */}
        <Box
          style={{
            position: 'relative',
            width: '100%',
            height: 400,
            borderRadius: 12,
            overflow: 'hidden',
            background: '#0a0a0a',
          }}
        >
          <Cropper
            image={imageSrc}
            crop={crop}
            zoom={zoom}
            aspect={16 / 9}
            cropShape="rect"
            showGrid={true}
            onCropChange={setCrop}
            onZoomChange={setZoom}
            onCropComplete={onCropComplete}
          />
        </Box>

        <Stack gap={4}>
          <Text size="xs" c="dimmed">Zoom</Text>
          <Slider
            value={zoom}
            min={1}
            max={3}
            step={0.01}
            onChange={setZoom}
            color="vibe-purple"
            size="sm"
            label={null}
          />
        </Stack>

        <Group justify="flex-end">
          <Button variant="subtle" color="gray" leftSection={<IconX size={14} />} onClick={onClose}>
            Cancelar
          </Button>
          <Button
            color="vibe-purple"
            leftSection={<IconCheck size={14} />}
            onClick={handleConfirm}
            loading={loading}
          >
            Usar esta foto
          </Button>
        </Group>
      </Stack>
    </Modal>
  );
}
