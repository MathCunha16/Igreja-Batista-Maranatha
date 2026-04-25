package br.com.maranatha.application.impl.album.photo;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.photo.CreatePhotoCommand;
import br.com.maranatha.application.port.in.album.photo.CreatePhotoUseCase;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.PhotoRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Photo;
import org.slf4j.Logger;

import java.util.UUID;

public class CreatePhotoImpl implements CreatePhotoUseCase {

    private final PhotoRepositoryPort photoRepositoryPort;
    private final AlbumRepositoryPort albumRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    private final Logger logger = org.slf4j.LoggerFactory.getLogger(CreatePhotoImpl.class);

    public CreatePhotoImpl(PhotoRepositoryPort photoRepositoryPort, AlbumRepositoryPort albumRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        this.photoRepositoryPort = photoRepositoryPort;
        this.albumRepositoryPort = albumRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    public Photo execute(CreatePhotoCommand command) {

        if(!albumRepositoryPort.existsById(command.albumId())) {
            throw new ResourceNotFoundException("Album", command.albumId());
        }

        if(!fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())) {
            throw new InvalidImageException("Invalid file type. Only images are allowed.");
        }

        String fileKey = fileStorageUtil.generateUniqueFileKey(
                "albums/" + command.albumId() + "/photos",
                command.fileName(),
                command.contentType()
        );

        fileStoragePort.upload(fileKey, command.photoInputStream(), command.contentType());
        String photoUrl = fileStorageUtil.buildPublicUrl(fileKey);

        Photo photo = new Photo();
        photo.setId(UUID.randomUUID());
        photo.setAlbumId(command.albumId());
        photo.setUrl(photoUrl);
        photo.setCaption(command.caption());
        photo.setCreatedAt(java.time.LocalDateTime.now());

        try {
            return photoRepositoryPort.save(photo);
        } catch (Exception dbException) {
            logger.error("Error saving photo to DB. Initiating compensation: deleting uploaded file '{}'.", fileKey);
            fileStorageUtil.deleteSilently(fileStoragePort, fileKey);
            throw dbException;
        }

    }
}
