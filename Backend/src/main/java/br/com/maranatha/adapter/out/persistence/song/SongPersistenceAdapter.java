package br.com.maranatha.adapter.out.persistence.song;

import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.domain.model.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class SongPersistenceAdapter implements SongRepositoryPort {

    private final SpringDataSongRepository springDataSongRepository;
    private final SongMapper mapper;

    public SongPersistenceAdapter(SpringDataSongRepository springDataSongRepository, SongMapper mapper) {
        this.springDataSongRepository = springDataSongRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Song> findById(UUID id) {
        return springDataSongRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Song save(Song song) {
        SongEntity entity = mapper.toEntity(song);
        SongEntity savedEntity = springDataSongRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public Page<Song> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size).withSort(Sort.by("createdAt").descending());
        return springDataSongRepository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public Page<Song> search(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return springDataSongRepository.search(query, pageable).map(mapper::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return springDataSongRepository.existsById(id);
    }

    @Override
    public boolean existsByTitleAndArtist(String title, String artist) {
        return springDataSongRepository.existsByTitleIgnoreCaseAndArtistIgnoreCase(title, artist);
    }

    @Override
    public void deleteById(UUID id) {
        springDataSongRepository.deleteById(id);
    }
}
