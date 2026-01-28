package br.com.maranatha.adapter.in.web.prayer;

import br.com.maranatha.adapter.in.web.prayer.dto.CreatePrayerRequestWebDTO;
import br.com.maranatha.adapter.in.web.prayer.dto.PrayerFeedResponse;
import br.com.maranatha.application.port.in.prayer.CreatePrayerCommand;
import br.com.maranatha.application.port.in.prayer.CreatePrayerRequestUseCase;
import br.com.maranatha.application.port.in.prayer.ListAllRequestsUseCase;
import br.com.maranatha.application.port.in.prayer.ListPublicRequestsUseCase;
import br.com.maranatha.domain.model.PrayerRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/prayer-requests")
public class PrayerRequestController implements PrayerRequestAPI {

    private final CreatePrayerRequestUseCase createPrayerRequestUseCase;
    private final ListPublicRequestsUseCase listPublicRequestsUseCase;
    private final ListAllRequestsUseCase listAllRequestsUseCase;

    public PrayerRequestController(CreatePrayerRequestUseCase createPrayerRequestUseCase, ListPublicRequestsUseCase listPublicRequestsUseCase, ListAllRequestsUseCase listAllRequestsUseCase) {
        this.createPrayerRequestUseCase = createPrayerRequestUseCase;
        this.listPublicRequestsUseCase = listPublicRequestsUseCase;
        this.listAllRequestsUseCase = listAllRequestsUseCase;
    }

    @PostMapping
    @Override
    public ResponseEntity<Void> create(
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

        createPrayerRequestUseCase.execute(command);

        return ResponseEntity.status(HttpStatus.CREATED).build();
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
                req.isAnonymous() ? "Anônimo" : req.getAuthorName(),
                req.getCreatedAt()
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
                req.isAnonymous() ? "Anônimo" : req.getAuthorName(),
                req.getCreatedAt()
        ));

        return ResponseEntity.ok(dtoPage);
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
