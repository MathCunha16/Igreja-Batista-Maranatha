package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.ministry.*;
import br.com.maranatha.application.port.in.ministry.*;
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

    @Bean
    public UpdateMinistryUseCase updateMinistryUseCase(
            MinistryRepositoryPort ministryRepositoryPort,
            UserRepositoryPort userRepositoryPort,
            FileStoragePort fileStoragePort,
            FileStorageUtil fileStorageUtil
    ) {
        return new UpdateMinistryImpl
                (ministryRepositoryPort,
                        userRepositoryPort,
                        fileStoragePort,
                        fileStorageUtil
                );
    }

    @Bean
    public AddMemberToMinistryUseCase addMemberToMinistryUseCase(
            MinistryRepositoryPort ministryRepositoryPort,
            UserRepositoryPort userRepositoryPort
    ) {
        return new AddMemberToMinistryImpl(
                ministryRepositoryPort,
                userRepositoryPort);
    }

    @Bean
    public RemoveMembersUseCase removeMembersUseCase(MinistryRepositoryPort ministryRepositoryPort) {
        return new RemoveMembersImpl(ministryRepositoryPort);
    }

    @Bean
    public GetMinistryByIdUseCase getMinistryByIdUseCase(MinistryRepositoryPort ministryRepositoryPort) {
        return new GetMinistryByIdImpl(ministryRepositoryPort);
    }

    @Bean
    public GetAllMembersUseCase getAllMembersUseCase(MinistryRepositoryPort ministryRepositoryPort) {
        return new GetAllMembersImpl(ministryRepositoryPort);
    }

    @Bean
    public UpdateMemberRoleUseCase updateMemberRoleUseCase(MinistryRepositoryPort ministryRepositoryPort) {
        return new UpdateMemberRoleImpl(ministryRepositoryPort);
    }
}