package br.com.maranatha.application.impl.album.photo;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.photo.DeletePhotoUseCase;
import br.com.maranatha.application.port.out.persistence.PhotoRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Photo;

import java.util.UUID;

public class DeletePhotoImpl implements DeletePhotoUseCase {

    private final PhotoRepositoryPort photoRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    public DeletePhotoImpl(PhotoRepositoryPort photoRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        this.photoRepositoryPort = photoRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    public void execute(UUID photoId) {
        Photo photo = photoRepositoryPort.findById(photoId)
                        .orElseThrow(() -> new ResourceNotFoundException("Photo", photoId));

        photoRepositoryPort.deleteById(photoId);
        String fileKey = fileStorageUtil.extractFileKeyFromUrl(photo.getUrl());
        fileStoragePort.delete(fileKey);
    }
}
