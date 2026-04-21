package br.com.maranatha.adapter.in.web.event.registration.dto;

import br.com.maranatha.domain.model.enums.BillingMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;
import org.springframework.format.annotation.NumberFormat;

import java.util.UUID;

public record CreateRegistrationRequest(

        @NotNull
        UUID ticketId,

        @Size(max = 49, message = "Access code must be at most 49 characters")
        String accessCode,

        @CPF(message = "CPF must be valid")
        String cpf,

        @NumberFormat(pattern = "###########")
        String phone,

        BillingMethod billingMethod // can be null, in case of free events
) {
}
