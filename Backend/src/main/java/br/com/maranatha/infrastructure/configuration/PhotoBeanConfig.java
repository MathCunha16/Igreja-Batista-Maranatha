package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.album.photo.*;
import br.com.maranatha.application.port.in.album.photo.*;
import br.com.maranatha.application.port.out.external.photo.ImportPhotosNotifierPort;
import br.com.maranatha.application.port.out.notification.NotificationPort;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.PhotoRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PhotoBeanConfig {

    @Bean
    public CreatePhotoUseCase createPhotoUseCase(PhotoRepositoryPort photoRepositoryPort, AlbumRepositoryPort albumRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil){
        return new CreatePhotoImpl(
                photoRepositoryPort,
                albumRepositoryPort,
                fileStoragePort,
                fileStorageUtil
        );
    }

    @Bean
    public GetPhotoByIdUseCase getPhotoByIdUseCase(PhotoRepositoryPort photoRepositoryPort){
        return new GetPhotoByIdImpl(photoRepositoryPort);
    }

    @Bean
    public GetAllPhotosByAlbumUseCase getAllPhotosByAlbumUseCase(PhotoRepositoryPort photoRepositoryPort){
        return new GetAllPhotosByAlbumImpl(photoRepositoryPort);
    }

    @Bean
    public DeletePhotoUseCase deletePhotoUseCase(PhotoRepositoryPort photoRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil){
        return new DeletePhotoImpl(photoRepositoryPort, fileStoragePort, fileStorageUtil);
    }

    @Bean
    public UpdatePhotoCaptionUseCase updatePhotoCaptionUseCase(PhotoRepositoryPort photoRepositoryPort){
        return new UpdatePhotoCaptionImpl(photoRepositoryPort);
    }

    @Bean
    public ImportGooglePhotosUseCase importGooglePhotosUseCase(AlbumRepositoryPort albumRepositoryPort, ImportPhotosNotifierPort importPhotosNotifierPort){
        return new ImportGooglePhotosImpl(
                albumRepositoryPort,
                importPhotosNotifierPort
        );
    }

    @Bean
    public ProcessImportCallbackUseCase processImportCallbackUseCase (NotificationPort notificationPort){
        return new ProcessImportCallbackImpl(notificationPort);
    }
}
