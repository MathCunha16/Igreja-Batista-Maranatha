package br.com.maranatha.adapter.in.web.culto;

import br.com.maranatha.adapter.in.web.culto.dto.CreateCultoRequest;
import br.com.maranatha.adapter.in.web.culto.dto.CultoViewResponse;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.culto.CreateCultoCommand;
import br.com.maranatha.application.port.in.culto.CreateCultoUseCase;
import br.com.maranatha.application.port.in.culto.GetAllCultosUseCase;
import br.com.maranatha.application.port.in.culto.GetCultoByIdUseCase;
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
    private final CultoWebMapper cultoWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public CultoController(CreateCultoUseCase createCultoUseCase, GetCultoByIdUseCase getCultoByIdUseCase, GetAllCultosUseCase getAllCultosUseCase, CultoWebMapper cultoWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createCultoUseCase = createCultoUseCase;
        this.getCultoByIdUseCase = getCultoByIdUseCase;
        this.getAllCultosUseCase = getAllCultosUseCase;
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

}