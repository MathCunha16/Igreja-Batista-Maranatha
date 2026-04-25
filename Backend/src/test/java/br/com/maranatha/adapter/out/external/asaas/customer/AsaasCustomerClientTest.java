package br.com.maranatha.adapter.out.external.asaas.customer;

import br.com.maranatha.adapter.out.external.asaas.customer.dto.AsaasCustomerResponse;
import br.com.maranatha.adapter.out.external.asaas.customer.dto.CreateAsaasCustomerRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsaasCustomerClientTest {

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

    private AsaasCustomerClient asaasCustomerClient;

    @BeforeEach
    void setUp() {
        asaasCustomerClient = new AsaasCustomerClient(webClient);
    }

    @Test
    @DisplayName("Should create customer successfully")
    @SuppressWarnings("unchecked")
    void shouldCreateCustomerSuccessfully() {
        // ARRANGE
        CreateAsaasCustomerRequest request = new CreateAsaasCustomerRequest("John Doe", "12345678901", "john@example.com", "11999999999");
        AsaasCustomerResponse expectedResponse = new AsaasCustomerResponse("cus_12345");

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/customers")).thenReturn(requestBodySpec);
        when(requestBodySpec.accept(MediaType.APPLICATION_JSON)).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(AsaasCustomerResponse.class)).thenReturn(Mono.just(expectedResponse));

        // ACT
        AsaasCustomerResponse actualResponse = asaasCustomerClient.createCustomer(request);

        // ASSERT
        assertNotNull(actualResponse);
        assertEquals(expectedResponse.asaasCustomerId(), actualResponse.asaasCustomerId());

        verify(webClient).post();
        verify(requestBodyUriSpec).uri("/customers");
        verify(requestBodySpec).bodyValue(request);
    }

    @Test
    @DisplayName("Should delete customer successfully")
    @SuppressWarnings("unchecked")
    void shouldDeleteCustomerSuccessfully() {
        // ARRANGE
        String customerId = "cus_12345";

        when(webClient.delete()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/customers/{id}", customerId)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.accept(MediaType.APPLICATION_JSON)).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Void.class)).thenReturn(Mono.empty());

        // ACT
        asaasCustomerClient.deleteCustomer(customerId);

        // ASSERT
        verify(webClient).delete();
        verify(requestHeadersUriSpec).uri("/customers/{id}", customerId);
    }
}
