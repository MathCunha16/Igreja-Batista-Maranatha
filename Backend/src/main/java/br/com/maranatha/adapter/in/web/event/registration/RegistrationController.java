package br.com.maranatha.adapter.in.web.event.registration;

import br.com.maranatha.adapter.in.web.event.registration.dto.CheckInRequest;
import br.com.maranatha.adapter.in.web.event.registration.dto.CreateRegistrationRequest;
import br.com.maranatha.adapter.in.web.event.registration.dto.RegistrationViewResponse;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.event.registration.*;
import br.com.maranatha.domain.model.Registration;
import jakarta.validation.Valid;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class RegistrationController implements RegistrationApi{

    private final CreateRegistrationUseCase createRegistrationUseCase;
    private final GetAllByUserUseCase getAllByUserUseCase;
    private final GetAllByEventUseCase getAllByEventUseCase;
    private final GetRegistrationByIdUseCase getRegistrationByIdUseCase;
    private final GenerateRegistrationQRCodeUseCase generateRegistrationQRCodeUseCase;
    private final CheckInRegistrationUseCase checkInRegistrationUseCase;
    private final RegistrationWebMapper registrationWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public RegistrationController(CreateRegistrationUseCase createRegistrationUseCase, GetAllByUserUseCase getAllByUserUseCase, GetAllByEventUseCase getAllByEventUseCase, GetRegistrationByIdUseCase getRegistrationByIdUseCase, GenerateRegistrationQRCodeUseCase generateRegistrationQRCodeUseCase, CheckInRegistrationUseCase checkInRegistrationUseCase, RegistrationWebMapper registrationWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createRegistrationUseCase = createRegistrationUseCase;
        this.getAllByUserUseCase = getAllByUserUseCase;
        this.getAllByEventUseCase = getAllByEventUseCase;
        this.getRegistrationByIdUseCase = getRegistrationByIdUseCase;
        this.generateRegistrationQRCodeUseCase = generateRegistrationQRCodeUseCase;
        this.checkInRegistrationUseCase = checkInRegistrationUseCase;
        this.registrationWebMapper = registrationWebMapper;
        this.uriLocationBuilderHelper = uriLocationBuilderHelper;
    }

    @PostMapping("/events/{eventId}/registrations")
    @PreAuthorize("isAuthenticated()")
    @Override
    public ResponseEntity<RegistrationViewResponse> create(
            @PathVariable UUID eventId,
            @RequestBody @Valid CreateRegistrationRequest request,
            @AuthenticationPrincipal Jwt jwt
    )
    {
        UUID userId = UUID.fromString(jwt.getClaimAsString("sub"));
        CreateRegistrationCommand command = registrationWebMapper.toCommand(request, eventId, userId);
        Registration registration = createRegistrationUseCase.execute(command);
        URI location = uriLocationBuilderHelper.buildLocationUri(registration.getId());
        return ResponseEntity.created(location).body(registrationWebMapper.toResponse(registration));
    }

    @GetMapping("/events/{eventId}/registrations")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Page<RegistrationViewResponse>> getAllByEvent(
            @PathVariable UUID eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        Page<Registration> registrations = getAllByEventUseCase.execute(eventId, page, size);
        return ResponseEntity.ok(registrations.map(registrationWebMapper::toResponse));
    }

    @GetMapping("/registrations/{id}")
    @PreAuthorize("isAuthenticated()")
    @Override
    public ResponseEntity<RegistrationViewResponse> getRegistrationById(@PathVariable UUID id){
        return ResponseEntity.ok(registrationWebMapper.toResponse(getRegistrationByIdUseCase.execute(id)));
    }

    @GetMapping("/registrations/me")
    @PreAuthorize("isAuthenticated()")
    @Override
    public ResponseEntity<Page<RegistrationViewResponse>> getAllByUser(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        UUID userId = UUID.fromString(jwt.getClaimAsString("sub"));
        Page<Registration> registrations = getAllByUserUseCase.execute(userId, page, size);
        return ResponseEntity.ok(registrations.map(registrationWebMapper::toResponse));
    }

    @GetMapping("/registrations/{id}/qrcode")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Resource> getRegistrationQrCode(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ){
        UUID userId = UUID.fromString(jwt.getClaimAsString("sub"));
        byte[] qrCode = generateRegistrationQRCodeUseCase.execute(id, userId);
        Resource resource = new ByteArrayResource(qrCode);
        return ResponseEntity.ok().contentLength(qrCode.length).contentType(MediaType.IMAGE_PNG).body(resource);
    }

    @PatchMapping("/registrations/check-in")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<RegistrationViewResponse> checkInRegistration(
            @RequestBody @Valid CheckInRequest request)
    {
        Registration registration = checkInRegistrationUseCase.execute(request.qrCodePayload());
        return ResponseEntity.ok(registrationWebMapper.toResponse(registration));
    }

}
