package br.com.maranatha.adapter.in.web.culto;

import br.com.maranatha.adapter.in.web.culto.dto.CreateCultoRequest;
import br.com.maranatha.adapter.in.web.culto.dto.CreateCultoResponse;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.culto.CreateCultoCommand;
import br.com.maranatha.application.port.in.culto.CreateCultoUseCase;
import br.com.maranatha.domain.model.Culto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/cultos")
public class CultoController implements CultoApi{

    private final CreateCultoUseCase createCultoUseCase;
    private final CultoWebMapper cultoWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public CultoController(CreateCultoUseCase createCultoUseCase, CultoWebMapper cultoWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createCultoUseCase = createCultoUseCase;
        this.cultoWebMapper = cultoWebMapper;
        this.uriLocationBuilderHelper = uriLocationBuilderHelper;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<CreateCultoResponse> create(
            @RequestPart("request") @Valid CreateCultoRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file
    ){
        CreateCultoCommand createCommand = cultoWebMapper.toCommand(request, file);

        Culto savedCulto = createCultoUseCase.execute(createCommand);

        CreateCultoResponse response = cultoWebMapper.toResponse(savedCulto);

        URI location = uriLocationBuilderHelper.buildLocationUri(savedCulto.getId());
        return ResponseEntity.created(location).body(response);
    }

}
