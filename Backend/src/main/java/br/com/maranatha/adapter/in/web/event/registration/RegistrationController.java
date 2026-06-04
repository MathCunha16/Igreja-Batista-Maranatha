package br.com.maranatha.adapter.in.web.event.registration;

import br.com.maranatha.adapter.in.web.event.registration.dto.*;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.exception.ForbiddenAccessException;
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
import java.util.Arrays;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class RegistrationController implements RegistrationApi{

    private final CreateRegistrationUseCase createRegistrationUseCase;
    private final CreateGuestRegistrationUseCase createGuestRegistrationUseCase;
    private final GetAllByUserUseCase getAllByUserUseCase;
    private final GetAllByEventUseCase getAllByEventUseCase;
    private final GetRegistrationByIdUseCase getRegistrationByIdUseCase;
    private final GenerateRegistrationQRCodeUseCase generateRegistrationQRCodeUseCase;
    private final CheckInRegistrationUseCase checkInRegistrationUseCase;
    private final CancelRegistrationUseCase cancelRegistrationCommand;
    private final RegistrationWebMapper registrationWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public RegistrationController(CreateRegistrationUseCase createRegistrationUseCase, CreateGuestRegistrationUseCase createGuestRegistrationUseCase, GetAllByUserUseCase getAllByUserUseCase, GetAllByEventUseCase getAllByEventUseCase, GetRegistrationByIdUseCase getRegistrationByIdUseCase, GenerateRegistrationQRCodeUseCase generateRegistrationQRCodeUseCase, CheckInRegistrationUseCase checkInRegistrationUseCase, CancelRegistrationUseCase cancelRegistrationCommand, RegistrationWebMapper registrationWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createRegistrationUseCase = createRegistrationUseCase;
        this.createGuestRegistrationUseCase = createGuestRegistrationUseCase;
        this.getAllByUserUseCase = getAllByUserUseCase;
        this.getAllByEventUseCase = getAllByEventUseCase;
        this.getRegistrationByIdUseCase = getRegistrationByIdUseCase;
        this.generateRegistrationQRCodeUseCase = generateRegistrationQRCodeUseCase;
        this.checkInRegistrationUseCase = checkInRegistrationUseCase;
        this.cancelRegistrationCommand = cancelRegistrationCommand;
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
        CreateRegistrationOutput output = createRegistrationUseCase.execute(command);
        URI location = uriLocationBuilderHelper.buildLocationUri(output.registration().getId());
        return ResponseEntity.created(location).body(registrationWebMapper.toResponse(output));
    }

    @PostMapping("/events/{eventId}/registrations/guest")
    @Override
    public ResponseEntity<RegistrationViewResponse> createForGuests(
            @PathVariable UUID eventId,
            @RequestBody @Valid CreateGuestRegistrationRequest request
            )
    {
        CreateGuestRegistrationCommand command = registrationWebMapper.toGuestRegistrationCommand(request, eventId);
        CreateRegistrationOutput output = createGuestRegistrationUseCase.execute(command);
        URI location = uriLocationBuilderHelper.buildLocationUri(output.registration().getId());
        return ResponseEntity.created(location).body(registrationWebMapper.toResponse(output));
    }

    @GetMapping("/events/{eventId}/registrations")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Page<RegistrationViewResponseWithUserDetails>> getAllByEvent(
            @PathVariable UUID eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        Page<RegistrationWithUserDetails> registrations = getAllByEventUseCase.execute(eventId, page, size);
        return ResponseEntity.ok(registrations.map(registrationWebMapper::toResponseWithUserDetails));
    }

    @GetMapping("/registrations/{id}")
    @PreAuthorize("isAuthenticated()")
    @Override
    public ResponseEntity<RegistrationViewResponse> getRegistrationById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ){
        Registration registration = getRegistrationByIdUseCase.execute(id);
        UUID requesterUserId = parseUserId(jwt);

        if (!isAdmin(jwt) && !requesterUserId.equals(registration.getUserId())) {
            throw new ForbiddenAccessException("You are not allowed to access this resource");
        }

        return ResponseEntity.ok(registrationWebMapper.toResponse(registration));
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
        Page<RegistrationWithBilling> registrations = getAllByUserUseCase.execute(userId, page, size);
        return ResponseEntity.ok(registrations.map(registrationWebMapper::toResponse));
    }

    @GetMapping(value = "/registrations/{registrationId}/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    @PreAuthorize("isAuthenticated()")
    @Override
    public ResponseEntity<Resource> getRegistrationQrCode(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID registrationId
    ){
        UUID userId = parseUserId(jwt);
        byte[] qrCode = generateRegistrationQRCodeUseCase.execute(registrationId, userId);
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

    @PatchMapping("/registrations/{registrationId}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<RegistrationViewResponse> cancelRegistration(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID registrationId
    ){
        UUID requesterId = parseUserId(jwt);
        Registration registration = cancelRegistrationCommand.execute(
                new CancelRegistrationCommand(requesterId, registrationId, isAdmin(jwt))
        );
        return ResponseEntity.ok( registrationWebMapper.toResponse(registration));
    }

    private UUID parseUserId(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("sub"));
    }

    private boolean isAdmin(Jwt jwt) {
        String scope = jwt.getClaimAsString("scope");
        if (scope == null || scope.isBlank()) {
            return false;
        }

        return Arrays.asList(scope.split("\\s+")).contains("ADMIN");
    }

}
