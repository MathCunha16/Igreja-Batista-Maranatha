package br.com.maranatha.adapter.out.external.asaas.pix;

import br.com.maranatha.adapter.out.external.asaas.pix.dto.AsaasPixResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsaasPixClientTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    private AsaasPixClient asaasPixClient;

    @BeforeEach
    void setUp() {
        asaasPixClient = new AsaasPixClient(webClient);
    }

    @Test
    @DisplayName("Should get pix data successfully")
    @SuppressWarnings("unchecked")
    void shouldGetPixDataSuccessfully() {
        // ARRANGE
        String billingId = "pay_123456789";
        AsaasPixResponse expectedResponse = new AsaasPixResponse("encodedImage", "payload", LocalDateTime.now());

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/payments/{id}/pixQrCode", billingId)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.accept(MediaType.APPLICATION_JSON)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(AsaasPixResponse.class)).thenReturn(Mono.just(expectedResponse));

        // ACT
        AsaasPixResponse actualResponse = asaasPixClient.getPixData(billingId);

        // ASSERT
        assertNotNull(actualResponse);
        assertEquals(expectedResponse.encodedImage(), actualResponse.encodedImage());
        assertEquals(expectedResponse.payload(), actualResponse.payload());
        
        verify(webClient).get();
        verify(requestHeadersUriSpec).uri("/payments/{id}/pixQrCode", billingId);
    }
}
