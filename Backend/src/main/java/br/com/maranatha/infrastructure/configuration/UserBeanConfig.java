package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.user.CreateUserImpl;
import br.com.maranatha.application.impl.user.GetUserSummaryImpl;
import br.com.maranatha.application.impl.user.SearchUsersImpl;
import br.com.maranatha.application.impl.user.UploadUserPhotoImpl;
import br.com.maranatha.application.port.in.user.CreateUserUseCase;
import br.com.maranatha.application.port.in.user.GetUserSummaryUseCase;
import br.com.maranatha.application.port.in.user.SearchUsersUseCase;
import br.com.maranatha.application.port.in.user.UploadUserPhotoUseCase;
import br.com.maranatha.application.port.out.security.PasswordEncoderPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.infrastructure.configuration.properties.StorageProperties;
import br.com.maranatha.application.utils.FileStorageUtil;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserBeanConfig {

    @Bean
    public CreateUserUseCase createUserUseCase(
            UserRepositoryPort userRepositoryPort,
            PasswordEncoderPort passwordEncoderPort,
            StorageProperties storageProperties
    ) {
        return new CreateUserImpl(
                userRepositoryPort,
                passwordEncoderPort,
                storageProperties.getDefaultProfileImageKey());
    }

    @Bean
    public GetUserSummaryUseCase getUserSummaryUseCase(UserRepositoryPort userRepositoryPort) {
        return new GetUserSummaryImpl(userRepositoryPort);
    }

    @Bean
    public UploadUserPhotoUseCase uploadUserPhotoUseCase(UserRepositoryPort userRepositoryPort,
                                                         FileStoragePort fileStoragePort,
                                                         FileStorageUtil fileStorageUtil) {

        return new UploadUserPhotoImpl(userRepositoryPort, fileStoragePort, fileStorageUtil);
    }

    @Bean
    public SearchUsersUseCase searchUsersUseCase(UserRepositoryPort userRepositoryPort) {
        return new SearchUsersImpl(userRepositoryPort);
    }
}
