package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.culto.*;
import br.com.maranatha.application.port.in.culto.*;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CultoBeanConfig {

    @Bean
    public CreateCultoUseCase createCultoUseCase(
            CultoRepositoryPort cultoRepositoryPort,
            FileStoragePort fileStoragePort,
            FileStorageUtil fileStorageUtil) {
        return new CreateCultoImpl(
                cultoRepositoryPort,
                fileStoragePort,
                fileStorageUtil);
    }

    @Bean
    public GetCultoByIdUseCase getCultoByIdUseCase(CultoRepositoryPort cultoRepositoryPort) {
        return new GetCultoByIdImpl(cultoRepositoryPort);
    }

    @Bean
    public GetAllCultosUseCase getAllCultosUseCase(CultoRepositoryPort cultoRepositoryPort) {
        return new GetAllCultosImpl(cultoRepositoryPort);
    }

    @Bean
    public DeleteCultoByIdUseCase deleteCultoByIdUseCase(
            CultoRepositoryPort cultoRepositoryPort,
            FileStoragePort fileStoragePort,
            FileStorageUtil fileStorageUtil) {
        return new DeleteCultoByIdImpl(
                cultoRepositoryPort,
                fileStoragePort,
                fileStorageUtil);
    }

    @Bean
    public UpdateCultoUseCase updateCultoUseCase(CultoRepositoryPort cultoRepositoryPort,
                                                 FileStoragePort fileStoragePort,
                                                 FileStorageUtil fileStorageUtil)
    {
        return new UpdateCultoImpl(
                cultoRepositoryPort,
                fileStoragePort,
                fileStorageUtil);
    }

    @Bean
    public SearchCultosUseCase searchCultosUseCase(CultoRepositoryPort cultoRepositoryPort) {
        return new SearchCultosImpl(cultoRepositoryPort);
    }
}