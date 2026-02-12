package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.culto.CreateCultoImpl;
import br.com.maranatha.application.impl.culto.GetAllCultosImpl;
import br.com.maranatha.application.impl.culto.GetCultoByIdImpl;
import br.com.maranatha.application.port.in.culto.CreateCultoUseCase;
import br.com.maranatha.application.port.in.culto.GetAllCultosUseCase;
import br.com.maranatha.application.port.in.culto.GetCultoByIdUseCase;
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
}