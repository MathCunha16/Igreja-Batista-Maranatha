package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.DeleteEventUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Event;

import java.util.UUID;

public class DeleteEventImpl implements DeleteEventUseCase {

    private final EventRepositoryPort eventRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    public DeleteEventImpl(EventRepositoryPort eventRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        this.eventRepositoryPort = eventRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    public void execute(UUID id) {
        Event event = eventRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", id));

        String bannerUrl = event.getBannerUrl();
        if (bannerUrl != null && !bannerUrl.isBlank()) {
            String fileKey = fileStorageUtil.extractFileKeyFromUrl(bannerUrl);
            fileStorageUtil.deleteSilently(fileStoragePort, fileKey);
        }

        eventRepositoryPort.deleteById(id);
    }
}
