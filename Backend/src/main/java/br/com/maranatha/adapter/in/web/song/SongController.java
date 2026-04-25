package br.com.maranatha.adapter.in.web.song;

import br.com.maranatha.adapter.in.web.song.dto.CreateSongRequest;
import br.com.maranatha.adapter.in.web.song.dto.SongResponse;
import br.com.maranatha.adapter.in.web.song.dto.UpdateSongRequest;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.song.*;
import br.com.maranatha.domain.model.Song;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/songs")
public class SongController implements SongApi {

    private final CreateSongUseCase createSongUseCase;
    private final UpdateSongUseCase updateSongUseCase;
    private final DeleteSongUseCase deleteSongUseCase;
    private final GetSongByIdUseCase getSongByIdUseCase;
    private final GetAllSongsUseCase getAllSongsUseCase;
    private final SearchSongsUseCase searchSongsUseCase;
    private final SongWebMapper mapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public SongController(CreateSongUseCase createSongUseCase, UpdateSongUseCase updateSongUseCase, DeleteSongUseCase deleteSongUseCase, GetSongByIdUseCase getSongByIdUseCase, GetAllSongsUseCase getAllSongsUseCase, SearchSongsUseCase searchSongsUseCase, SongWebMapper mapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createSongUseCase = createSongUseCase;
        this.updateSongUseCase = updateSongUseCase;
        this.deleteSongUseCase = deleteSongUseCase;
        this.getSongByIdUseCase = getSongByIdUseCase;
        this.getAllSongsUseCase = getAllSongsUseCase;
        this.searchSongsUseCase = searchSongsUseCase;
        this.mapper = mapper;
        this.uriLocationBuilderHelper = uriLocationBuilderHelper;
    }

    @Override
    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<SongResponse> create(@RequestBody @Valid CreateSongRequest request) {
        Song song = createSongUseCase.execute(mapper.toCommand(request));
        URI location = uriLocationBuilderHelper.buildLocationUri(song.getId());
        return ResponseEntity.created(location).body(mapper.toResponse(song));
    }

    @Override
    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<SongResponse> update(@PathVariable UUID id, @RequestBody @Valid UpdateSongRequest request) {
        Song song = updateSongUseCase.execute(mapper.toCommand(request, id));
        return ResponseEntity.ok(mapper.toResponse(song));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<SongResponse> getById(@PathVariable UUID id) {
        Song song = getSongByIdUseCase.execute(id);
        return ResponseEntity.ok(mapper.toResponse(song));
    }

    @Override
    @GetMapping
    public ResponseEntity<Page<SongResponse>> getAll(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        Page<Song> songs = getAllSongsUseCase.execute(page, size);
        return ResponseEntity.ok(songs.map(mapper::toResponse));
    }

    @Override
    @GetMapping("/search")
    public ResponseEntity<Page<SongResponse>> search(@RequestParam(required = false) String query, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        Page<Song> songs = searchSongsUseCase.execute(new SearchSongsQuery(query, page, size));
        return ResponseEntity.ok(songs.map(mapper::toResponse));
    }

    @Override
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<Void> deleteById(@PathVariable UUID id) {
        deleteSongUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
