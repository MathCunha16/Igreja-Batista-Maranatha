package br.com.maranatha.adapter.out.external.asaas.billing;

import br.com.maranatha.adapter.out.external.asaas.billing.dto.AsaasBillingResponse;
import br.com.maranatha.adapter.out.external.asaas.billing.dto.CreateAsaasBillingRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class AsaasBillingClient {

    private final WebClient asaasWebClient;

    public AsaasBillingClient(WebClient asaasWebClient) {
        this.asaasWebClient = asaasWebClient;
    }

    public AsaasBillingResponse createBilling(CreateAsaasBillingRequest request) {
        return asaasWebClient.post()
                .uri("/payments")
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AsaasBillingResponse.class)
                .block();
    }

    public void refundBilling(String paymentId) {
        asaasWebClient.post()
                .uri("/lean/payments/{id}/refund", paymentId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public void cancelBilling(String paymentId) {
        asaasWebClient.delete()
                .uri("/payments/{id}", paymentId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }
}
