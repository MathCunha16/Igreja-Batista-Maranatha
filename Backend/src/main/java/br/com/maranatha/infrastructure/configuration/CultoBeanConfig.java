package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.culto.CreateCultoImpl;
import br.com.maranatha.application.port.in.culto.CreateCultoUseCase;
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
}
