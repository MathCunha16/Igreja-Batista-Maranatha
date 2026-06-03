package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.user.*;
import br.com.maranatha.application.port.in.user.*;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.infrastructure.configuration.properties.StorageProperties;
import br.com.maranatha.application.utils.FileStorageUtil;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserBeanConfig {

    @Bean
    public CreateUserUseCase createUserUseCase(
            UserRepositoryPort userRepositoryPort,
            PasswordEncoderPort passwordEncoderPort,
            StorageProperties storageProperties,
            ApplicationEventPublisher publisher
    ) {
        return new CreateUserImpl(
                userRepositoryPort,
                passwordEncoderPort,
                storageProperties.getDefaultProfileImageKey(),
                publisher);
    }

    @Bean
    public GetUserByIdUseCase getUserByIdUseCase(UserRepositoryPort userRepositoryPort) {
        return new GetUserByIdImpl(userRepositoryPort);
    }

    @Bean
    public UploadUserPhotoUseCase uploadUserPhotoUseCase(UserRepositoryPort userRepositoryPort,
                                                         FileStoragePort fileStoragePort,
                                                         FileStorageUtil fileStorageUtil,
                                                         StorageProperties storageProperties) {

        return new UploadUserPhotoImpl(userRepositoryPort, fileStoragePort, fileStorageUtil, storageProperties.getDefaultProfileImageKey());
    }

    @Bean
    public SearchUsersUseCase searchUsersUseCase(UserRepositoryPort userRepositoryPort) {
        return new SearchUsersImpl(userRepositoryPort);
    }

    @Bean
    public GetAllUsersUseCase getAllUsersUseCase(UserRepositoryPort userRepositoryPort) {
        return new GetAllUsersImpl(userRepositoryPort);
    }

    @Bean
    public GetUserDetailsUseCase getUserDetailsUseCase(UserRepositoryPort userRepositoryPort){
        return new GetUserDetailsImpl(userRepositoryPort);
    }

    @Bean
    public UpdateUserUseCase updateUserUseCase(UserRepositoryPort userRepositoryPort, PasswordEncoderPort passwordEncoderPort){
        return new UpdateUserImpl(userRepositoryPort, passwordEncoderPort);
    }
}
