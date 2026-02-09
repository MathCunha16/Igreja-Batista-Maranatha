package br.com.maranatha.adapter.in.web.ministry;

import br.com.maranatha.adapter.in.web.ministry.dto.CreateMinistryRequest;
import br.com.maranatha.application.port.in.ministry.CreateMinistryCommand;
import br.com.maranatha.application.port.in.ministry.CreateMinistryUseCase;
import br.com.maranatha.application.port.in.ministry.DeleteMinistryCommand;
import br.com.maranatha.application.port.in.ministry.DeleteMinistryUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ministries")
public class MinistryController implements MinistryApi {

    private final CreateMinistryUseCase createMinistryUseCase;
    private final DeleteMinistryUseCase deleteMinistryUseCase;

    public MinistryController(CreateMinistryUseCase createMinistryUseCase, DeleteMinistryUseCase deleteMinistryUseCase) {
        this.createMinistryUseCase = createMinistryUseCase;
        this.deleteMinistryUseCase = deleteMinistryUseCase;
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
}
