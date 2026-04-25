package br.com.maranatha.adapter.out.persistence.song;

import br.com.maranatha.domain.model.Song;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SongMapper {

    Song toDomain(SongEntity entity);

    SongEntity toEntity(Song domain);
}
