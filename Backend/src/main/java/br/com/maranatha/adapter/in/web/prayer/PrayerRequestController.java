package br.com.maranatha.adapter.in.web.prayer;

import br.com.maranatha.adapter.in.web.prayer.dto.CreatePrayerRequestWebDTO;
import br.com.maranatha.application.port.in.prayer.CreatePrayerCommand;
import br.com.maranatha.application.port.in.prayer.CreatePrayerRequestUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/prayer-requests")
public class PrayerRequestController implements PrayerRequestAPI {

    private final CreatePrayerRequestUseCase createPrayerRequestUseCase;

    public PrayerRequestController(CreatePrayerRequestUseCase createPrayerRequestUseCase) {
        this.createPrayerRequestUseCase = createPrayerRequestUseCase;
    }

    @PostMapping
    @Override
    public ResponseEntity<Void> create(
            @RequestBody @Valid CreatePrayerRequestWebDTO requestDTO,
            Authentication authentication){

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

    private UUID extractUserId(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated() &&
                authentication.getPrincipal() instanceof Jwt jwt) {
            return UUID.fromString(jwt.getSubject());
        }
        return null;
    }
}
