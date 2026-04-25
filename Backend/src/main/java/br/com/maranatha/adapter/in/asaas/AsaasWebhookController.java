package br.com.maranatha.adapter.in.asaas;

import br.com.maranatha.adapter.in.asaas.dto.AsaasWebhookRequest;
import br.com.maranatha.application.port.in.billing.ConfirmPaymentUseCase;
import br.com.maranatha.application.port.in.billing.UpdateBillingStatusCommand;
import br.com.maranatha.application.port.in.billing.UpdateBillingStatusUseCase;
import br.com.maranatha.domain.model.enums.BillingStatus;
import br.com.maranatha.infrastructure.configuration.properties.AsaasProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/asaas/webhooks")
public class AsaasWebhookController {

    private final ConfirmPaymentUseCase confirmPaymentUseCase;
    private final UpdateBillingStatusUseCase updateBillingStatusUseCase;
    private final AsaasWebMapper mapper;
    private final AsaasProperties asaasProperties;

    public AsaasWebhookController(ConfirmPaymentUseCase confirmPaymentUseCase,
                                  UpdateBillingStatusUseCase updateBillingStatusUseCase,
                                  AsaasWebMapper mapper,
                                  AsaasProperties asaasProperties) {
        this.confirmPaymentUseCase = confirmPaymentUseCase;
        this.updateBillingStatusUseCase = updateBillingStatusUseCase;
        this.mapper = mapper;
        this.asaasProperties = asaasProperties;
    }

    @PostMapping
    public ResponseEntity<Void> handleWebhook(
            @RequestHeader("asaas-access-token") String receivedToken,
            @RequestBody AsaasWebhookRequest request) {

        if (receivedToken == null || !receivedToken.equals(asaasProperties.getWebhookSecret())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        AsaasEvent event;
        try {
            event = AsaasEvent.valueOf(request.event());
        } catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.status(HttpStatus.OK).build();
        }

        switch (event) {
            case PAYMENT_CONFIRMED, PAYMENT_RECEIVED -> confirmPaymentUseCase.execute(mapper.toCommand(request));

            case PAYMENT_REFUNDED -> updateBillingStatusUseCase.execute(new UpdateBillingStatusCommand(
                    request.payment().id(),
                    BillingStatus.REFUNDED
            ));

            case PAYMENT_REFUND_DENIED -> updateBillingStatusUseCase.execute(new UpdateBillingStatusCommand(
                    request.payment().id(),
                    BillingStatus.PAID
            ));

            case PAYMENT_REFUND_IN_PROGRESS -> updateBillingStatusUseCase.execute(new UpdateBillingStatusCommand(
                    request.payment().id(),
                    BillingStatus.PROCESSING_REFUND
            ));

            case PAYMENT_DELETED -> updateBillingStatusUseCase.execute(new UpdateBillingStatusCommand(
                    request.payment().id(),
                    BillingStatus.CANCELED
            ));
        }

        return ResponseEntity.ok().build();
    }
}
