package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.ministry.CreateMinistryImpl;
import br.com.maranatha.application.impl.ministry.DeleteMinistryImpl;
import br.com.maranatha.application.impl.ministry.GetAllByUserIdImpl;
import br.com.maranatha.application.impl.ministry.GetAllMinistriesImpl;
import br.com.maranatha.application.port.in.ministry.CreateMinistryUseCase;
import br.com.maranatha.application.port.in.ministry.DeleteMinistryUseCase;
import br.com.maranatha.application.port.in.ministry.GetAllByUserIdUseCase;
import br.com.maranatha.application.port.in.ministry.GetAllMinistriesUseCase;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinistryBeanConfig {

    @Bean
    public CreateMinistryUseCase createMinistryUseCase(
            MinistryRepositoryPort ministryRepositoryPort,
            UserRepositoryPort userRepositoryPort,
            FileStoragePort fileStoragePort,
            FileStorageUtil fileStorageUtil) {
        return new CreateMinistryImpl(
                ministryRepositoryPort,
                userRepositoryPort,
                fileStoragePort,
                fileStorageUtil
        );
    }

    @Bean
    public DeleteMinistryUseCase deleteMinistryUseCase(
            MinistryRepositoryPort ministryRepositoryPort,
            FileStoragePort fileStoragePort) {
        return new DeleteMinistryImpl(ministryRepositoryPort, fileStoragePort);
    }

    @Bean
    public GetAllMinistriesUseCase getAllMinistriesUseCase(MinistryRepositoryPort ministryRepositoryPort) {
        return new GetAllMinistriesImpl(ministryRepositoryPort);
    }

    @Bean
    public GetAllByUserIdUseCase getAllByUserIdUseCase(
            MinistryRepositoryPort ministryRepositoryPort,
            UserRepositoryPort userRepositoryPort) {
        return new GetAllByUserIdImpl(
                ministryRepositoryPort,
                userRepositoryPort);
    }
}