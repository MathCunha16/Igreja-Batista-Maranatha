package br.com.maranatha.adapter.out.persistence.album;

import br.com.maranatha.domain.model.Album;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AlbumMapper {

    @Mapping(target = "culto", ignore = true)
    @Mapping(target = "event", ignore = true)
    AlbumEntity toEntity(Album album);

    @Mapping(target = "cultoId", source = "culto.id")
    @Mapping(target = "eventId", source = "event.id")
    Album toDomain(AlbumEntity albumEntity);
}
