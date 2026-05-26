package br.com.maranatha.application.impl.album;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.DeleteAlbumUseCase;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.PhotoRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Album;
import br.com.maranatha.domain.model.Photo;

import java.util.List;
import java.util.UUID;

public class DeleteAlbumImpl implements DeleteAlbumUseCase {

    private final AlbumRepositoryPort albumRepositoryPort;
    private final PhotoRepositoryPort photoRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    public DeleteAlbumImpl(AlbumRepositoryPort albumRepositoryPort, PhotoRepositoryPort photoRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        this.albumRepositoryPort = albumRepositoryPort;
        this.photoRepositoryPort = photoRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    public void execute(UUID id) {
        Album album = albumRepositoryPort.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Album", id));

        if(photoRepositoryPort.existsByAlbumId(id)) {
            List<Photo> albumPhotos = photoRepositoryPort.findAllByAlbumId(id);
            for (Photo photo : albumPhotos){
                String fileKey = fileStorageUtil.extractFileKeyFromUrl(photo.getUrl());
                fileStoragePort.delete(fileKey);
                photoRepositoryPort.deleteById(photo.getId());
            }
        }

        if (album.getCoverPhotoUrl() != null && !album.getCoverPhotoUrl().isBlank()) {
            String fileKey = fileStorageUtil.extractFileKeyFromUrl(album.getCoverPhotoUrl());
            fileStoragePort.delete(fileKey);
        }

        albumRepositoryPort.deleteById(id);
    }
}
