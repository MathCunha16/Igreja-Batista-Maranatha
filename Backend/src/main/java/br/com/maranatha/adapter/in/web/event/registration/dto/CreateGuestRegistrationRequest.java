package br.com.maranatha.adapter.in.web.event.registration.dto;

import br.com.maranatha.domain.model.enums.BillingMethod;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.br.CPF;

import java.util.UUID;

public record CreateGuestRegistrationRequest(
        @NotNull
        UUID ticketId,
        @NotBlank @Size(min = 3, max = 100) String fullName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 128) String password,
        @CPF String cpf,
        @Pattern(regexp = "\\d{11}") String phone,
        String accessCode,
        BillingMethod billingMethod
) {
}
