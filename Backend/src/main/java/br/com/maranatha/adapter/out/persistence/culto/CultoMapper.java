package br.com.maranatha.adapter.out.persistence.culto;

import br.com.maranatha.adapter.out.persistence.song.SongEntity;
import br.com.maranatha.domain.model.Culto;
import br.com.maranatha.domain.model.CultoSetlistItem;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface CultoMapper {

    @Mapping(target = "setList", source = "setlist")
    Culto toDomain(CultoEntity cultoEntity);

    @Mapping(target = "setlist", source = "setList")
    CultoEntity toEntity(Culto culto);

    // Setlist: Entity → Domain
    @Mapping(target = "cultoId", source = "id.cultoId")
    @Mapping(target = "songId", source = "id.songId")
    CultoSetlistItem toSetlistItemDomain(CultoSetlistEntity entity);

    // Setlist: Domain → Entity
    @Mapping(target = "id.cultoId", source = "cultoId")
    @Mapping(target = "id.songId", source = "songId")
    @Mapping(target = "culto", ignore = true)
    @Mapping(target = "song", expression = "java(mapSongIdToEntity(item.getSongId()))")
    CultoSetlistEntity toSetlistItemEntity(CultoSetlistItem item);

    default SongEntity mapSongIdToEntity(UUID songId) {
        if (songId == null) return null;
        SongEntity song = new SongEntity();
        song.setId(songId);
        return song;
    }

    @AfterMapping
    default void linkSetlist(@MappingTarget CultoEntity cultoEntity) {
        if (cultoEntity.getSetlist() != null) {
            cultoEntity.getSetlist().forEach(item -> item.setCulto(cultoEntity));
        }
    }
}