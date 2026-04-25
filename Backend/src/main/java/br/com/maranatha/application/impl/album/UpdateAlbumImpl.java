package br.com.maranatha.application.impl.album;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.CreateAlbumCommand;
import br.com.maranatha.application.port.in.album.UpdateAlbumUseCase;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Album;
import org.slf4j.Logger;

import java.util.UUID;

public class UpdateAlbumImpl implements UpdateAlbumUseCase {

    private final AlbumRepositoryPort albumRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    private final Logger logger = org.slf4j.LoggerFactory.getLogger(UpdateAlbumImpl.class);

    public UpdateAlbumImpl(AlbumRepositoryPort albumRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        this.albumRepositoryPort = albumRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    public Album execute(UUID id, CreateAlbumCommand command) {

        Album album = albumRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Album", id));


        String oldFileKey = (album.getCoverPhotoUrl() != null) ? fileStorageUtil.extractFileKeyFromUrl(album.getCoverPhotoUrl()) : null;
        String newFileKey = null;

        if (command.photoInputStream() != null) {
            if (!fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())) {
                throw new InvalidImageException("Invalid file type. Only images are allowed.");
            }

            newFileKey = fileStorageUtil.generateUniqueFileKey(
                    "albums",
                    command.fileName(),
                    command.contentType()
            );

            fileStoragePort.upload(newFileKey, command.photoInputStream(), command.contentType());
            album.setCoverPhotoUrl(fileStorageUtil.buildPublicUrl(newFileKey));
        }

        if(command.title() != null) album.setTitle(command.title());
        if(command.description() != null) album.setDescription(command.description());
        if(command.externalLinkUrl() != null) album.setExternalLinkUrl(command.externalLinkUrl());
        if(command.eventId() != null) album.setEventId(command.eventId());
        if(command.cultoId() != null) album.setCultoId(command.cultoId());
        album.setUpdatedAt(java.time.LocalDateTime.now());

        try {
            album = albumRepositoryPort.save(album);

            if (newFileKey != null && oldFileKey != null) {
                fileStorageUtil.deleteSilently(fileStoragePort, oldFileKey);
            }

            return album;
        } catch (Exception dbException) {
            if (newFileKey != null) {
                logger.error("Error updating album in DB. Compensating: deleting NEW file '{}'.", newFileKey);
                fileStorageUtil.deleteSilently(fileStoragePort, newFileKey);
            }
            throw dbException;
        }

    }
}
