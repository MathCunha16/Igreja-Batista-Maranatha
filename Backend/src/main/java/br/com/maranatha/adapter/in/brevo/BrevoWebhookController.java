package br.com.maranatha.adapter.in.brevo;

import br.com.maranatha.adapter.in.brevo.dto.BrevoWebhookRequest;
import br.com.maranatha.application.port.in.email.ProcessEmailWebhookUseCase;
import br.com.maranatha.infrastructure.configuration.properties.BrevoProperties;
import org.slf4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/brevo/webhooks")
public class BrevoWebhookController {

    private final ProcessEmailWebhookUseCase processEmailWebhookUseCase;
    private final BrevoProperties brevoProperties;

    private final Logger logger = org.slf4j.LoggerFactory.getLogger(BrevoWebhookController.class);

    public BrevoWebhookController(ProcessEmailWebhookUseCase processEmailWebhookUseCase, BrevoProperties brevoProperties) {
        this.processEmailWebhookUseCase = processEmailWebhookUseCase;
        this.brevoProperties = brevoProperties;
    }

    @PostMapping
    public ResponseEntity<Void> handleWebhook(
            @RequestHeader(value = "Brevo-Access-Token") String receivedToken,
            @RequestBody BrevoWebhookRequest request
    ){
        if(receivedToken == null || !receivedToken.equals(brevoProperties.getWebhookSecret())){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (request.xMailinCustom() != null) {
            try {
                UUID emailLogId = UUID.fromString(request.xMailinCustom());
                processEmailWebhookUseCase.processWebhook(emailLogId, request.event().toString().toLowerCase());
            } catch (IllegalArgumentException e) {
               logger.error("Error processing webhook: {}", e.getMessage());
            }
        }

        return ResponseEntity.ok().build();
    }

}
