package br.com.maranatha.adapter.in.web.ministry;

import br.com.maranatha.adapter.in.web.ministry.dto.CreateMinistryRequest;
import br.com.maranatha.adapter.in.web.ministry.dto.MinistryViewResponse;
import br.com.maranatha.application.port.in.ministry.*;
import br.com.maranatha.domain.model.Ministry;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ministries")
public class MinistryController implements MinistryApi {

    private final CreateMinistryUseCase createMinistryUseCase;
    private final DeleteMinistryUseCase deleteMinistryUseCase;
    private final GetAllMinistriesUseCase getAllMinistriesUseCase;
    private final GetAllByUserIdUseCase getAllByUserIdUseCase;
    private final MinistryWebMapper ministryWebMapper;

    public MinistryController(CreateMinistryUseCase createMinistryUseCase, DeleteMinistryUseCase deleteMinistryUseCase, GetAllMinistriesUseCase getAllMinistriesUseCase, GetAllByUserIdUseCase getAllByUserIdUseCase, MinistryWebMapper ministryWebMapper) {
        this.createMinistryUseCase = createMinistryUseCase;
        this.deleteMinistryUseCase = deleteMinistryUseCase;
        this.getAllMinistriesUseCase = getAllMinistriesUseCase;
        this.getAllByUserIdUseCase = getAllByUserIdUseCase;
        this.ministryWebMapper = ministryWebMapper;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Void> create(
            @RequestPart("request") @Valid CreateMinistryRequest request,
            @RequestPart("file") MultipartFile file) throws IOException
    {

        CreateMinistryCommand command = new CreateMinistryCommand(
                request.name(),
                request.description(),
                request.leaderId(),
                file.getInputStream(),
                file.getContentType(),
                file.getOriginalFilename()
        );

        createMinistryUseCase.execute(command);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("{ministryId}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Void> delete(@PathVariable UUID ministryId){
        deleteMinistryUseCase.execute(new DeleteMinistryCommand(ministryId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Override
    public ResponseEntity<Page<MinistryViewResponse>> listAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size)
    {
        Page<Ministry> domainPage = getAllMinistriesUseCase.execute(page, size);

        Page<MinistryViewResponse> response = domainPage.map(ministryWebMapper::toViewResponse);

        return ResponseEntity.ok(response);
    }

    @GetMapping("my-ministries")
    public ResponseEntity<Page<MinistryViewResponse>> listByUserId(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size)
    {
        UUID userId = UUID.fromString(jwt.getSubject());
        Page<Ministry> domainPage = getAllByUserIdUseCase.execute(userId, page, size);
        Page<MinistryViewResponse> response = domainPage.map(ministryWebMapper::toViewResponse);

        return ResponseEntity.ok(response);
    }
}