package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.culto.*;
import br.com.maranatha.application.port.in.album.DeleteAlbumUseCase;
import br.com.maranatha.application.port.in.culto.*;
import br.com.maranatha.application.port.out.persistence.AlbumRepositoryPort;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CultoBeanConfig {

    @Bean
    public CreateCultoUseCase createCultoUseCase(
            CultoRepositoryPort cultoRepositoryPort,
            SongRepositoryPort songRepositoryPort,
            FileStoragePort fileStoragePort,
            FileStorageUtil fileStorageUtil) {
        return new CreateCultoImpl(
                cultoRepositoryPort,
                songRepositoryPort,
                fileStoragePort,
                fileStorageUtil);
    }

    @Bean
    public GetCultoByIdUseCase getCultoByIdUseCase(CultoRepositoryPort cultoRepositoryPort, AlbumRepositoryPort albumRepositoryPort) {
        return new GetCultoByIdImpl(
                cultoRepositoryPort,
                albumRepositoryPort);
    }

    @Bean
    public GetAllCultosUseCase getAllCultosUseCase(CultoRepositoryPort cultoRepositoryPort) {
        return new GetAllCultosImpl(cultoRepositoryPort);
    }

    @Bean
    public DeleteCultoByIdUseCase deleteCultoByIdUseCase(
            CultoRepositoryPort cultoRepositoryPort,
            AlbumRepositoryPort albumRepositoryPort,
            DeleteAlbumUseCase deleteAlbumUseCase,
            FileStoragePort fileStoragePort,
            FileStorageUtil fileStorageUtil) {
        return new DeleteCultoByIdImpl(
                cultoRepositoryPort,
                albumRepositoryPort,
                deleteAlbumUseCase,
                fileStoragePort,
                fileStorageUtil);
    }

    @Bean
    public UpdateCultoUseCase updateCultoUseCase(CultoRepositoryPort cultoRepositoryPort,
                                                 SongRepositoryPort songRepositoryPort,
                                                 FileStoragePort fileStoragePort,
                                                 FileStorageUtil fileStorageUtil)
    {
        return new UpdateCultoImpl(
                cultoRepositoryPort,
                songRepositoryPort,
                fileStoragePort,
                fileStorageUtil);
    }

    @Bean
    public SearchCultosUseCase searchCultosUseCase(CultoRepositoryPort cultoRepositoryPort) {
        return new SearchCultosImpl(cultoRepositoryPort);
    }

    @Bean
    public AddSongToSetlistUseCase addSongToSetlistUseCase(CultoRepositoryPort cultoRepositoryPort, SongRepositoryPort songRepositoryPort) {
        return new AddSongToSetlistImpl(cultoRepositoryPort, songRepositoryPort);
    }

    @Bean
    public RemoveSongFromSetlistUseCase removeSongFromSetlistUseCase(CultoRepositoryPort cultoRepositoryPort) {
        return new RemoveSongFromSetlistImpl(cultoRepositoryPort);
    }

    @Bean
    public ReorderSetlistUseCase reorderSetlistUseCase(CultoRepositoryPort cultoRepositoryPort, SongRepositoryPort songRepositoryPort) {
        return new ReorderSetlistImpl(cultoRepositoryPort, songRepositoryPort);
    }
}