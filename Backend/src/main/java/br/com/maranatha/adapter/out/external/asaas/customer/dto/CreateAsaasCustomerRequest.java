package br.com.maranatha.adapter.out.external.asaas.customer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record CreateAsaasCustomerRequest(
        @NotBlank(message = "Customer name is required")
        String name,

        @NotBlank(message = "Customer cpf is required")  @JsonProperty("cpfCnpj")
        String cpf,

        String email,

        @JsonProperty("mobilePhone")
        String phone
) {
}
