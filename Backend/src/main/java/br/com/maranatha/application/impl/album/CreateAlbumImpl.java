package br.com.maranatha.application.impl.album;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.CreateAlbumCommand;
import br.com.maranatha.application.port.in.album.CreateAlbumUseCase;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Album;
import org.slf4j.Logger;

import java.time.LocalDateTime;
import java.util.UUID;

public class CreateAlbumImpl implements CreateAlbumUseCase {

    private final AlbumRepositoryPort albumRepositoryPort;
    private final CultoRepositoryPort cultoRepositoryPort;
    private final EventRepositoryPort eventRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    private final Logger logger = org.slf4j.LoggerFactory.getLogger(CreateAlbumImpl.class);

    public CreateAlbumImpl(AlbumRepositoryPort albumRepositoryPort, CultoRepositoryPort cultoRepositoryPort, EventRepositoryPort eventRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        this.albumRepositoryPort = albumRepositoryPort;
        this.cultoRepositoryPort = cultoRepositoryPort;
        this.eventRepositoryPort = eventRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    public Album execute(CreateAlbumCommand command) {

        if (!fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())) {
            throw new InvalidImageException("Invalid file type. Only images are allowed.");
        }

        if (command.cultoId() != null && !cultoRepositoryPort.existsById(command.cultoId())) {
            throw new ResourceNotFoundException("Culto", command.cultoId());
        }

        if (command.eventId() != null && !eventRepositoryPort.existsById(command.eventId())) {
            throw new ResourceNotFoundException("Event", command.eventId());
        }

        String fileKey = fileStorageUtil.generateUniqueFileKey(
                "albums",
                command.fileName(),
                command.contentType()
        );

        fileStoragePort.upload(fileKey, command.photoInputStream(), command.contentType());
        String coverPhotoUrl = fileStorageUtil.buildPublicUrl(fileKey);

        Album album = new Album();
        album.setId(UUID.randomUUID());
        album.setTitle(command.title());
        album.setDescription(command.description());
        album.setCultoId(command.cultoId());
        album.setEventId(command.eventId());
        album.setExternalLinkUrl(command.externalLinkUrl());
        album.setCoverPhotoUrl(coverPhotoUrl);
        album.setCreatedAt(LocalDateTime.now());

        try{
            return albumRepositoryPort.save(album);
        } catch (Exception dbException) {
            logger.error("Error saving album to DB. Initiating compensation: deleting uploaded file '{}'.", fileKey);
            fileStorageUtil.deleteSilently(fileStoragePort, fileKey);
            throw dbException;
        }

    }
}
