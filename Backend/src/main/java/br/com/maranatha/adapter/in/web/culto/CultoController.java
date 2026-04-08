package br.com.maranatha.adapter.in.web.culto;

import br.com.maranatha.adapter.in.web.culto.dto.CreateCultoRequest;
import br.com.maranatha.adapter.in.web.culto.dto.CultoViewResponse;
import br.com.maranatha.adapter.in.web.culto.dto.UpdateCultoRequest;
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
    private final CultoWebMapper cultoWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public CultoController(CreateCultoUseCase createCultoUseCase, GetCultoByIdUseCase getCultoByIdUseCase, GetAllCultosUseCase getAllCultosUseCase, DeleteCultoByIdUseCase deleteCultoByIdUseCase, UpdateCultoUseCase updateCultoUseCase, SearchCultosUseCase searchCultosUseCase, CultoWebMapper cultoWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createCultoUseCase = createCultoUseCase;
        this.getCultoByIdUseCase = getCultoByIdUseCase;
        this.getAllCultosUseCase = getAllCultosUseCase;
        this.deleteCultoByIdUseCase = deleteCultoByIdUseCase;
        this.updateCultoUseCase = updateCultoUseCase;
        this.searchCultosUseCase = searchCultosUseCase;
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
    public ResponseEntity<CultoViewResponse> getById(@PathVariable UUID id){
        Culto culto = getCultoByIdUseCase.execute(id);
        return ResponseEntity.ok(cultoWebMapper.toResponse(culto));
    }

    @GetMapping
    public ResponseEntity<Page<CultoViewResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size)
    {
        Page<Culto> cultos = getAllCultosUseCase.execute(page, size);
        return ResponseEntity.ok(cultos.map(cultoWebMapper::toResponse));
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
    public ResponseEntity<Page<CultoViewResponse>> search(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        Page<Culto> cultos = searchCultosUseCase.execute(new SearchCultosQuery(query, page, size));
        return ResponseEntity.ok(cultos.map(cultoWebMapper::toResponse));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Void> deleteById(@PathVariable UUID id){
        deleteCultoByIdUseCase.execute(new DeleteCultoCommand(id));
        return ResponseEntity.noContent().build();
    }
}