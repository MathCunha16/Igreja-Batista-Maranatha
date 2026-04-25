package br.com.maranatha.adapter.in.web.event.registration.dto;

import br.com.maranatha.domain.model.enums.BillingMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

import java.util.UUID;

public record CreateRegistrationRequest(

        @NotNull
        UUID ticketId,

        @Size(max = 49, message = "Access code must be at most 49 characters")
        String accessCode,

        @CPF(message = "CPF must be valid")
        String cpf,

        @Pattern(regexp = "\\d{11}", message = "Phone must contain exactly 11 digits")
        String phone,

        BillingMethod billingMethod // can be null, in case of free events
) {
}
