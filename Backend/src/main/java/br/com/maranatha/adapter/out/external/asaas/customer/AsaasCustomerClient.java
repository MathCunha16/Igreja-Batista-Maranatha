package br.com.maranatha.adapter.out.external.asaas.customer;

import br.com.maranatha.adapter.out.external.asaas.customer.dto.AsaasCustomerResponse;
import br.com.maranatha.adapter.out.external.asaas.customer.dto.CreateAsaasCustomerRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class AsaasCustomerClient {

    private final WebClient asaasWebClient;

    public AsaasCustomerClient(WebClient asaasWebClient) {
        this.asaasWebClient = asaasWebClient;
    }

    public AsaasCustomerResponse createCustomer(CreateAsaasCustomerRequest request) {
        return asaasWebClient.post()
                .uri("/customers")
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AsaasCustomerResponse.class)
                .block();
    }

    public void deleteCustomer(String customerId) {
        asaasWebClient.delete()
                .uri("/customers/{id}", customerId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

}
