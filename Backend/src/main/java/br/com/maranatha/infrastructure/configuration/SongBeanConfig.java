package br.com.maranatha.infrastructure.configuration;

import br.com.maranatha.application.impl.song.*;
import br.com.maranatha.application.port.in.song.*;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SongBeanConfig {

    @Bean
    public CreateSongUseCase createSongUseCase(SongRepositoryPort songRepositoryPort) {
        return new CreateSongImpl(songRepositoryPort);
    }

    @Bean
    public UpdateSongUseCase updateSongUseCase(SongRepositoryPort songRepositoryPort) {
        return new UpdateSongImpl(songRepositoryPort);
    }

    @Bean
    public DeleteSongUseCase deleteSongUseCase(SongRepositoryPort songRepositoryPort) {
        return new DeleteSongImpl(songRepositoryPort);
    }

    @Bean
    public GetSongByIdUseCase getSongByIdUseCase(SongRepositoryPort songRepositoryPort) {
        return new GetSongByIdImpl(songRepositoryPort);
    }

    @Bean
    public GetAllSongsUseCase getAllSongsUseCase(SongRepositoryPort songRepositoryPort) {
        return new GetAllSongsImpl(songRepositoryPort);
    }

    @Bean
    public SearchSongsUseCase searchSongsUseCase(SongRepositoryPort songRepositoryPort) {
        return new SearchSongsImpl(songRepositoryPort);
    }
}
