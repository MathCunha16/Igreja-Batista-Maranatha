package br.com.maranatha.adapter.out.external.asaas.pix;

import br.com.maranatha.adapter.out.external.asaas.pix.dto.AsaasPixResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class AsaasPixClient {

    private final WebClient asaasWebClient;

    public AsaasPixClient(WebClient asaasWebClient) {
        this.asaasWebClient = asaasWebClient;
    }

    public AsaasPixResponse getPixData(String billingId) {
        return asaasWebClient.get()
                .uri("/payments/{id}/pixQrCode", billingId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(AsaasPixResponse.class)
                .block();
    }
}
