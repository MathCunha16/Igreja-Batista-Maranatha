package br.com.maranatha.adapter.out.persistence.album.photo;

import br.com.maranatha.domain.model.Photo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PhotoMapper {

    @Mapping(target = "album", ignore = true)
    PhotoEntity toEntity(Photo photo);

    @Mapping(target = "albumId", source = "album.id")
    Photo toDomain(PhotoEntity photoEntity);
}
