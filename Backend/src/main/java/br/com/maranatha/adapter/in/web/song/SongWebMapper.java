package br.com.maranatha.adapter.in.web.song;

import br.com.maranatha.adapter.in.web.song.dto.CreateSongRequest;
import br.com.maranatha.adapter.in.web.song.dto.SongResponse;
import br.com.maranatha.adapter.in.web.song.dto.UpdateSongRequest;
import br.com.maranatha.application.port.in.song.CreateSongCommand;
import br.com.maranatha.application.port.in.song.UpdateSongCommand;
import br.com.maranatha.domain.model.Song;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface SongWebMapper {

    CreateSongCommand toCommand(CreateSongRequest request);

    @Mapping(target = "id", source = "id")
    UpdateSongCommand toCommand(UpdateSongRequest request, UUID id);

    SongResponse toResponse(Song song);
}
