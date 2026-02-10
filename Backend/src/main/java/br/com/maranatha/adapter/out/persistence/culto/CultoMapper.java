package br.com.maranatha.adapter.out.persistence.culto;

import br.com.maranatha.domain.model.Culto;
import br.com.maranatha.domain.model.CultoSetlistItem;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CultoMapper {

    Culto toDomain(CultoEntity cultoEntity);

    CultoEntity toEntity(Culto culto);

    // Setlist: Entity → Domain
    @Mapping(target = "cultoId", source = "id.cultoId")
    @Mapping(target = "songId", source = "id.songId")
    CultoSetlistItem toSetlistItemDomain(CultoSetlistEntity entity);

    // Setlist: Domain → Entity
    @Mapping(target = "id.cultoId", source = "cultoId")
    @Mapping(target = "id.songId", source = "songId")
    @Mapping(target = "culto", ignore = true)
    @Mapping(target = "song", ignore = true)
    CultoSetlistEntity toSetlistItemEntity(CultoSetlistItem item);

    @AfterMapping
    default void linkSetlist(@MappingTarget CultoEntity cultoEntity) {
        if (cultoEntity.getSetlist() != null) {
            cultoEntity.getSetlist().forEach(item -> item.setCulto(cultoEntity));
        }
    }
}