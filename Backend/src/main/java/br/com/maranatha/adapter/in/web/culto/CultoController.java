package br.com.maranatha.adapter.in.web.culto;

import br.com.maranatha.adapter.in.web.culto.dto.*;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.culto.*;
import br.com.maranatha.domain.model.Culto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cultos")
public class CultoController implements CultoApi{

    private final CreateCultoUseCase createCultoUseCase;
    private final GetCultoByIdUseCase getCultoByIdUseCase;
    private final GetAllCultosUseCase getAllCultosUseCase;
    private final DeleteCultoByIdUseCase deleteCultoByIdUseCase;
    private final UpdateCultoUseCase updateCultoUseCase;
    private final SearchCultosUseCase searchCultosUseCase;
    private final AddSongToSetlistUseCase addSongToSetlistUseCase;
    private final RemoveSongFromSetlistUseCase removeSongFromSetlistUseCase;
    private final ReorderSetlistUseCase reorderSetlistUseCase;
    private final CultoWebMapper cultoWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public CultoController(CreateCultoUseCase createCultoUseCase, GetCultoByIdUseCase getCultoByIdUseCase, GetAllCultosUseCase getAllCultosUseCase, DeleteCultoByIdUseCase deleteCultoByIdUseCase, UpdateCultoUseCase updateCultoUseCase, SearchCultosUseCase searchCultosUseCase, AddSongToSetlistUseCase addSongToSetlistUseCase, RemoveSongFromSetlistUseCase removeSongFromSetlistUseCase, ReorderSetlistUseCase reorderSetlistUseCase, CultoWebMapper cultoWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createCultoUseCase = createCultoUseCase;
        this.getCultoByIdUseCase = getCultoByIdUseCase;
        this.getAllCultosUseCase = getAllCultosUseCase;
        this.deleteCultoByIdUseCase = deleteCultoByIdUseCase;
        this.updateCultoUseCase = updateCultoUseCase;
        this.searchCultosUseCase = searchCultosUseCase;
        this.addSongToSetlistUseCase = addSongToSetlistUseCase;
        this.removeSongFromSetlistUseCase = removeSongFromSetlistUseCase;
        this.reorderSetlistUseCase = reorderSetlistUseCase;
        this.cultoWebMapper = cultoWebMapper;
        this.uriLocationBuilderHelper = uriLocationBuilderHelper;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<CultoViewResponse> create(
            @RequestPart("request") @Valid CreateCultoRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file
    ){
        CreateCultoCommand createCommand = cultoWebMapper.toCommand(request, file);

        Culto savedCulto = createCultoUseCase.execute(createCommand);

        CultoViewResponse response = cultoWebMapper.toResponse(savedCulto);

        URI location = uriLocationBuilderHelper.buildLocationUri(savedCulto.getId());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    @Override
    public ResponseEntity<GetCultoByIdResponse> getById(@PathVariable UUID id){
        GetCultoByIdOutput culto = getCultoByIdUseCase.execute(id);
        return ResponseEntity.ok(cultoWebMapper.toResponseById(culto));
    }

    @GetMapping
    public ResponseEntity<Page<CultoListResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size)
    {
        Page<Culto> cultos = getAllCultosUseCase.execute(page, size);
        return ResponseEntity.ok(cultos.map(cultoWebMapper::toListResponse));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<CultoViewResponse> update(
            @PathVariable UUID id,
            @RequestPart("request") @Valid UpdateCultoRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file)
    {
        UpdateCultoCommand command = cultoWebMapper.updateCommand(request, id, file);
        Culto updatedCulto = updateCultoUseCase.execute(command);
        return ResponseEntity.ok(cultoWebMapper.toResponse(updatedCulto));
    }

    @GetMapping("/search")
    @Override
    public ResponseEntity<Page<CultoListResponse>> search(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        Page<Culto> cultos = searchCultosUseCase.execute(new SearchCultosQuery(query, page, size));
        return ResponseEntity.ok(cultos.map(cultoWebMapper::toListResponse));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<Void> deleteById(@PathVariable UUID id,
                                           @RequestBody boolean shouldDeleteAlbum
    ){
        deleteCultoByIdUseCase.execute(new DeleteCultoCommand(id, shouldDeleteAlbum));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/songs")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Void> addSong(@PathVariable UUID id, @RequestBody @Valid AddSongRequest request) {
        addSongToSetlistUseCase.execute(new AddSongToSetlistCommand(id, request.songId(), request.position()));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/songs/{songId}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Void> removeSong(@PathVariable UUID id, @PathVariable UUID songId) {
        removeSongFromSetlistUseCase.execute(id, songId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/songs/reorder")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Void> reorderSetlist(@PathVariable UUID id, @RequestBody @Valid ReorderSetlistRequest request) {
        List<SetListItemCommand> commands = cultoWebMapper.toCommandListFromWeb(request.setList());
        reorderSetlistUseCase.execute(new ReorderSetlistCommand(id, commands));
        return ResponseEntity.noContent().build();
    }
}