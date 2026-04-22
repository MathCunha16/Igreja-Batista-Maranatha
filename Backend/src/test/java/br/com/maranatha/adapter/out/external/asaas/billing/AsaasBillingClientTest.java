package br.com.maranatha.adapter.out.external.asaas.billing;

import br.com.maranatha.adapter.out.external.asaas.billing.dto.AsaasBillingResponse;
import br.com.maranatha.adapter.out.external.asaas.billing.dto.CreateAsaasBillingRequest;
import br.com.maranatha.domain.model.enums.BillingMethod;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsaasBillingClientTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    private AsaasBillingClient asaasBillingClient;

    @BeforeEach
    void setUp() {
        asaasBillingClient = new AsaasBillingClient(webClient);
    }

    @Test
    @DisplayName("Should create billing successfully")
    @SuppressWarnings("unchecked")
    void shouldCreateBillingSuccessfully() {
        // ARRANGE
        CreateAsaasBillingRequest request = new CreateAsaasBillingRequest("cus_12345", BillingMethod.PIX, BigDecimal.valueOf(100.0), LocalDate.now().plusDays(1));
        AsaasBillingResponse expectedResponse = new AsaasBillingResponse("pay_12345");

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/payments")).thenReturn(requestBodySpec);
        when(requestBodySpec.accept(MediaType.APPLICATION_JSON)).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(AsaasBillingResponse.class)).thenReturn(Mono.just(expectedResponse));

        // ACT
        AsaasBillingResponse actualResponse = asaasBillingClient.createBilling(request);

        // ASSERT
        assertNotNull(actualResponse);
        assertEquals(expectedResponse.externalTransactionId(), actualResponse.externalTransactionId());

        verify(webClient).post();
        verify(requestBodyUriSpec).uri("/payments");
        verify(requestBodySpec).bodyValue(request);
    }

    @Test
    @DisplayName("Should refund billing successfully")
    @SuppressWarnings("unchecked")
    void shouldRefundBillingSuccessfully() {
        // ARRANGE
        String paymentId = "pay_12345";

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/lean/payments/{id}/refund", paymentId)).thenReturn(requestBodySpec);
        when(requestBodySpec.accept(MediaType.APPLICATION_JSON)).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Void.class)).thenReturn(Mono.empty());

        // ACT
        asaasBillingClient.refundBilling(paymentId);

        // ASSERT
        verify(webClient).post();
        verify(requestBodyUriSpec).uri("/lean/payments/{id}/refund", paymentId);
    }

    @Test
    @DisplayName("Should cancel billing successfully")
    @SuppressWarnings("unchecked")
    void shouldCancelBillingSuccessfully() {
        // ARRANGE
        String paymentId = "pay_12345";

        when(webClient.delete()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/payments/{id}", paymentId)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.accept(MediaType.APPLICATION_JSON)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Void.class)).thenReturn(Mono.empty());

        // ACT
        asaasBillingClient.cancelBilling(paymentId);

        // ASSERT
        verify(webClient).delete();
        verify(requestHeadersUriSpec).uri("/payments/{id}", paymentId);
    }
}
