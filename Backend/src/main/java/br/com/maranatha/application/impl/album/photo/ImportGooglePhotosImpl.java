package br.com.maranatha.application.impl.album.photo;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.album.photo.ImportGooglePhotosCommand;
import br.com.maranatha.application.port.in.album.photo.ImportGooglePhotosUseCase;
import br.com.maranatha.application.port.out.external.photo.ImportPhotosNotifierPort;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

public class ImportGooglePhotosImpl implements ImportGooglePhotosUseCase {

    private final AlbumRepositoryPort albumRepositoryPort;
    private final ImportPhotosNotifierPort importPhotosNotifierPort;

    public ImportGooglePhotosImpl(AlbumRepositoryPort albumRepositoryPort, ImportPhotosNotifierPort importPhotosNotifierPort) {
        this.albumRepositoryPort = albumRepositoryPort;
        this.importPhotosNotifierPort = importPhotosNotifierPort;
    }

    @Override
    @Transactional(readOnly = true)
    public void execute(ImportGooglePhotosCommand command) {

        if(!albumRepositoryPort.existsById(command.albumId())) {
            throw new ResourceNotFoundException("Album", command.albumId());
        }

        importPhotosNotifierPort.notifyImport(command.albumId(), command.googlePhotosUrl(), command.adminId());

    }
}
