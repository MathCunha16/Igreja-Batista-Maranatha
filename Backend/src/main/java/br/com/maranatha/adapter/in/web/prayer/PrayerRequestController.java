package br.com.maranatha.adapter.in.web.prayer;

import br.com.maranatha.adapter.in.web.prayer.dto.CreatePrayerRequestWebDTO;
import br.com.maranatha.adapter.in.web.prayer.dto.PrayerFeedResponse;
import br.com.maranatha.adapter.in.web.prayer.dto.UpdatePrayerRequestStatusWebDTO;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.prayer.*;
import br.com.maranatha.domain.model.PrayerRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/prayer-requests")
public class PrayerRequestController implements PrayerRequestApi {

    private final CreatePrayerRequestUseCase createPrayerRequestUseCase;
    private final ListPublicRequestsUseCase listPublicRequestsUseCase;
    private final ListAllRequestsUseCase listAllRequestsUseCase;
    private final ListUserRequestsUseCase listUserRequestsUseCase;
    private final DeletePrayerUseCase deletePrayerUseCase;
    private final UpdatePrayerStatusUseCase updatePrayerStatusUseCase;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    private static final String ANONYMOUS = "Anônimo";

    public PrayerRequestController(CreatePrayerRequestUseCase createPrayerRequestUseCase, ListPublicRequestsUseCase listPublicRequestsUseCase, ListAllRequestsUseCase listAllRequestsUseCase, ListUserRequestsUseCase listUserRequestsUseCase, DeletePrayerUseCase deletePrayerUseCase, UpdatePrayerStatusUseCase updatePrayerStatusUseCase, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createPrayerRequestUseCase = createPrayerRequestUseCase;
        this.listPublicRequestsUseCase = listPublicRequestsUseCase;
        this.listAllRequestsUseCase = listAllRequestsUseCase;
        this.listUserRequestsUseCase = listUserRequestsUseCase;
        this.deletePrayerUseCase = deletePrayerUseCase;
        this.updatePrayerStatusUseCase = updatePrayerStatusUseCase;
        this.uriLocationBuilderHelper = uriLocationBuilderHelper;
    }

    @PostMapping
    @Override
    public ResponseEntity<PrayerFeedResponse> create(
            @RequestBody @Valid CreatePrayerRequestWebDTO requestDTO,
            Authentication authentication) {

        UUID loggedUserId = extractUserId(authentication); // ID can be null
        CreatePrayerCommand command = new CreatePrayerCommand(
                requestDTO.text(),
                requestDTO.isAnonymous(),
                requestDTO.isPrivate(),
                requestDTO.authorName(),
                loggedUserId
        );

        PrayerRequest savedPrayerRequest = createPrayerRequestUseCase.execute(command);
        PrayerFeedResponse response = toPrayerFeedResponse(savedPrayerRequest);

        URI location = uriLocationBuilderHelper.buildLocationUri(savedPrayerRequest.getId());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping()
    @Override
    public ResponseEntity<Page<PrayerFeedResponse>> listPublic(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<PrayerRequest> domainPage = listPublicRequestsUseCase.execute(page, size);

        Page<PrayerFeedResponse> dtoPage = domainPage.map(req -> new PrayerFeedResponse(
                req.getId(),
                req.getRequestText(),
                req.isAnonymous() ? ANONYMOUS : req.getAuthorName(),
                req.getCreatedAt(),
                req.getStatus()
        ));

        return ResponseEntity.ok(dtoPage);
    }

    @GetMapping("/admin")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    @Override
    public ResponseEntity<Page<PrayerFeedResponse>> listAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<PrayerRequest> domainPage = listAllRequestsUseCase.execute(page, size);

        Page<PrayerFeedResponse> dtoPage = domainPage.map(req -> new PrayerFeedResponse(
                req.getId(),
                req.getRequestText(),
                req.isAnonymous() ? ANONYMOUS : req.getAuthorName(),
                req.getCreatedAt(),
                req.getStatus()
        ));

        return ResponseEntity.ok(dtoPage);
    }

    @GetMapping("/mine")
    @Override
    public ResponseEntity<Page<PrayerFeedResponse>> listMine(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        UUID loggedUserId = extractUserId(authentication);

        if (loggedUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Page<PrayerRequest> domainPage = listUserRequestsUseCase.execute(loggedUserId, page, size);

        Page<PrayerFeedResponse> dtoPage = domainPage.map(req -> new PrayerFeedResponse(
                req.getId(),
                req.getRequestText(),
                req.isAnonymous() ? ANONYMOUS : req.getAuthorName(),
                req.getCreatedAt(),
                req.getStatus()
        ));

        return ResponseEntity.ok(dtoPage);
    }

    @DeleteMapping("/{id}")
    @Override
    public ResponseEntity<Void> delete(@PathVariable UUID id, Authentication authentication) {

        UUID loggedUserId = extractUserId(authentication);

        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> {
                    String auth = a.getAuthority();
                    return Objects.equals(auth, "SCOPE_ADMIN");
                });

        deletePrayerUseCase.execute(id, loggedUserId, isAdmin);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @Override
    public ResponseEntity<PrayerFeedResponse> updateStatus(
            @PathVariable UUID id,
            @RequestBody @Valid UpdatePrayerRequestStatusWebDTO requestDTO,
            Authentication authentication
    ) {

        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> {
                    String auth = a.getAuthority();
                    return Objects.equals(auth, "SCOPE_ADMIN");
                });

        UpdatePrayerStatusCommand command = new UpdatePrayerStatusCommand(
                id,
                requestDTO.status(),
                isAdmin
        );

        PrayerRequest updated = updatePrayerStatusUseCase.execute(command);

        return ResponseEntity.ok(toPrayerFeedResponse(updated));
    }


    private PrayerFeedResponse toPrayerFeedResponse(PrayerRequest prayerRequest) {
        return new PrayerFeedResponse(
                prayerRequest.getId(),
                prayerRequest.getRequestText(),
                prayerRequest.isAnonymous() ? ANONYMOUS : prayerRequest.getAuthorName(),
                prayerRequest.getCreatedAt(),
                prayerRequest.getStatus()
        );
    }

    // --- Helper method ---
    private UUID extractUserId(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated() &&
                authentication.getPrincipal() instanceof Jwt jwt) {
            return UUID.fromString(jwt.getSubject());
        }
        return null;
    }
}