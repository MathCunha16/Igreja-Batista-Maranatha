package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.album.CreateAlbumImpl;
import br.com.maranatha.application.impl.album.DeleteAlbumImpl;
import br.com.maranatha.application.impl.album.GetAlbumByIdImpl;
import br.com.maranatha.application.impl.album.GetAllAlbumsImpl;
import br.com.maranatha.application.port.in.album.CreateAlbumUseCase;
import br.com.maranatha.application.port.in.album.DeleteAlbumUseCase;
import br.com.maranatha.application.port.in.album.GetAlbumByIdUseCase;
import br.com.maranatha.application.port.in.album.GetAllAlbumsUseCase;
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
}
