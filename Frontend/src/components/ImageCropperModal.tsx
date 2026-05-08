import { useCallback, useState } from "react";
import { Box, Button, Group, Modal, Slider, Text } from "@mantine/core";
import Cropper from "react-easy-crop";
import type { Area } from "react-easy-crop";
import { getCroppedImg } from "@/utils/cropImage";

interface ImageCropperModalProps {
  opened: boolean;
  onClose: () => void;
  imageSrc: string;
  fileName: string;
  onCropComplete: (croppedFile: File) => void;
  title?: string;
  aspect?: number;
}

export function ImageCropperModal({
  opened,
  onClose,
  imageSrc,
  fileName,
  onCropComplete,
  title = "Ajustar imagem",
  aspect = 16 / 9,
}: ImageCropperModalProps) {
  const [crop, setCrop] = useState({ x: 0, y: 0 });
  const [zoom, setZoom] = useState(1);
  const [croppedAreaPixels, setCroppedAreaPixels] = useState<Area | null>(null);
  const [isProcessing, setIsProcessing] = useState(false);

  const onCropCompleteInternal = useCallback(
    (_croppedArea: Area, nextCroppedAreaPixels: Area) => {
      setCroppedAreaPixels(nextCroppedAreaPixels);
    },
    [],
  );

  const handleConfirm = async (): Promise<void> => {
    if (!croppedAreaPixels) {
      return;
    }

    try {
      setIsProcessing(true);
      const croppedFile = await getCroppedImg(imageSrc, croppedAreaPixels, fileName);
      onCropComplete(croppedFile);
      onClose();
    } catch (e) {
      console.error(e);
    } finally {
      setIsProcessing(false);
    }
  };

  return (
    <Modal
      opened={opened}
      onClose={onClose}
      title={<Text fw={600} size="lg">{title}</Text>}
      size="xl"
      centered
      closeOnClickOutside={false}
      closeOnEscape={false}
      withCloseButton={!isProcessing}
    >
      <Box
        style={{
          position: "relative",
          width: "100%",
          height: 400,
          backgroundColor: "#333",
          borderRadius: "var(--mantine-radius-md)",
          overflow: "hidden",
        }}
      >
        <Cropper
          image={imageSrc}
          crop={crop}
          zoom={zoom}
          aspect={aspect}
          onCropChange={setCrop}
          onCropComplete={onCropCompleteInternal}
          onZoomChange={setZoom}
        />
      </Box>

      <Box mt="xl">
        <Text size="sm" fw={500} mb="xs">
          Zoom
        </Text>
        <Slider
          value={zoom}
          min={1}
          max={3}
          step={0.1}
          onChange={setZoom}
          color="vibe-purple"
        />
      </Box>

      <Group justify="flex-end" mt="xl">
        <Button variant="subtle" color="gray" onClick={onClose} disabled={isProcessing}>
          Cancelar
        </Button>
        <Button color="vibe-purple" onClick={handleConfirm} loading={isProcessing}>
          Cortar e usar imagem
        </Button>
      </Group>
    </Modal>
  );
}
