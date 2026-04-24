package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.album.*;
import br.com.maranatha.application.port.in.album.*;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AlbumBeanConfig {

    @Bean
    CreateAlbumUseCase createAlbumUseCase (AlbumRepositoryPort albumRepositoryPort, CultoRepositoryPort cultoRepositoryPort, EventRepositoryPort eventRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        return new CreateAlbumImpl(
                albumRepositoryPort,
                cultoRepositoryPort,
                eventRepositoryPort,
                fileStoragePort,
                fileStorageUtil);
    }

    @Bean
    GetAlbumByIdUseCase getAlbumByIdUseCase (AlbumRepositoryPort albumRepositoryPort) {
        return new GetAlbumByIdImpl(albumRepositoryPort);
    }

    @Bean
    GetAllAlbumsUseCase getAllAlbumsUseCase (AlbumRepositoryPort albumRepositoryPort) {
        return new GetAllAlbumsImpl(albumRepositoryPort);
    }

    @Bean
    DeleteAlbumUseCase deleteAlbumUseCase (AlbumRepositoryPort albumRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        return new DeleteAlbumImpl(
                albumRepositoryPort,
                fileStoragePort,
                fileStorageUtil
        );
    }

    @Bean
    UpdateAlbumUseCase updateAlbumUseCase (AlbumRepositoryPort albumRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        return new UpdateAlbumImpl(
                albumRepositoryPort,
                fileStoragePort,
                fileStorageUtil
        );
    }
}
