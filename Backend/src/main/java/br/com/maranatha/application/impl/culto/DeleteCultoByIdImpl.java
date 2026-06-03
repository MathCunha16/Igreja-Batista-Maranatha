package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.DeleteAlbumUseCase;
import br.com.maranatha.application.port.in.culto.DeleteCultoByIdUseCase;
import br.com.maranatha.application.port.in.culto.DeleteCultoCommand;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Culto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

public class DeleteCultoByIdImpl implements DeleteCultoByIdUseCase {

    private final CultoRepositoryPort cultoRepositoryPort;
    private final AlbumRepositoryPort albumRepositoryPort;
    private final DeleteAlbumUseCase deleteAlbumUseCase;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    private static final String YOUTUBE_THUMBNAIL_PREFIX = "https://img.youtube.com/vi/";
    private static final Logger logger = LoggerFactory.getLogger(DeleteCultoByIdImpl.class);

    public DeleteCultoByIdImpl(CultoRepositoryPort cultoRepositoryPort,
                               AlbumRepositoryPort albumRepositoryPort, DeleteAlbumUseCase deleteAlbumUseCase, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        this.cultoRepositoryPort = cultoRepositoryPort;
        this.albumRepositoryPort = albumRepositoryPort;
        this.deleteAlbumUseCase = deleteAlbumUseCase;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    @Transactional
    public void execute(DeleteCultoCommand command) {
        Culto culto = cultoRepositoryPort.findById(command.cultoId())
                .orElseThrow(() -> new ResourceNotFoundException("Culto", command.cultoId()));

        albumRepositoryPort.findByCultoId(command.cultoId()).ifPresent(album -> {
            if (command.shouldDeleteAlbum()) {
                deleteAlbumUseCase.execute(album.getId());
                logger.info("Deleted album '{}' along with culto '{}'.", album.getId(), command.cultoId());
            } else {
                album.setCultoId(null);
                albumRepositoryPort.save(album);
                logger.info("Unlinked Culto '{}' from Album '{}' before deletion.", command.cultoId(), album.getId());
            }
        });

        String thumbnailUrl = culto.getThumbnailUrl();
        if (thumbnailUrl != null && !thumbnailUrl.startsWith(YOUTUBE_THUMBNAIL_PREFIX)) {
            String fileKey = fileStorageUtil.extractFileKeyFromUrl(thumbnailUrl);
            fileStorageUtil.deleteSilently(fileStoragePort, fileKey);
            logger.info("Deleted thumbnail '{}' for culto '{}'.", fileKey, command.cultoId());
        }

        cultoRepositoryPort.deleteById(command.cultoId());
    }
}
