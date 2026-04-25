package br.com.maranatha.application.impl.album;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.DeleteAlbumUseCase;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Album;

import java.util.UUID;

public class DeleteAlbumImpl implements DeleteAlbumUseCase {

    private final AlbumRepositoryPort albumRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    public DeleteAlbumImpl(AlbumRepositoryPort albumRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        this.albumRepositoryPort = albumRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }


    @Override
    public void execute(UUID id) {

        Album album = albumRepositoryPort.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Album", id));

        albumRepositoryPort.deleteById(id);
        
        if (album.getCoverPhotoUrl() != null && !album.getCoverPhotoUrl().isBlank()) {
            String fileKey = fileStorageUtil.extractFileKeyFromUrl(album.getCoverPhotoUrl());
            fileStoragePort.delete(fileKey);
        }

    }
}
