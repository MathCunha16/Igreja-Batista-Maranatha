package br.com.maranatha.adapter.out.external.asaas.customer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AsaasCustomerResponse(
        @JsonProperty("id")
        String asaasCustomerId
) {
}
