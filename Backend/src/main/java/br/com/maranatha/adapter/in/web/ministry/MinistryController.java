package br.com.maranatha.adapter.in.web.ministry;

import br.com.maranatha.adapter.in.web.ministry.dto.CreateMinistryRequest;
import br.com.maranatha.application.port.in.ministry.CreateMinistryCommand;
import br.com.maranatha.application.port.in.ministry.CreateMinistryUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/ministries")
public class MinistryController implements MinistryApi {

    private final CreateMinistryUseCase createMinistryUseCase;

    public MinistryController(CreateMinistryUseCase createMinistryUseCase) {
        this.createMinistryUseCase = createMinistryUseCase;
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
}
