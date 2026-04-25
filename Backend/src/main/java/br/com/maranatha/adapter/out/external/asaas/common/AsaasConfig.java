package br.com.maranatha.adapter.out.external.asaas.common;

import br.com.maranatha.adapter.out.external.asaas.common.dto.AsaasErrorResponse;
import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.ExternalServiceException;
import br.com.maranatha.infrastructure.configuration.properties.AsaasProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import java.util.stream.Collectors;

@Configuration
public class AsaasConfig {

    private final AsaasProperties asaasProperties;
    private final JsonMapper jsonMapper;

    public AsaasConfig(AsaasProperties asaasProperties, JsonMapper jsonMapper) {
        this.asaasProperties = asaasProperties;
        this.jsonMapper = jsonMapper;
    }

    @Bean
    public WebClient asaasWebClient() {
        return WebClient.builder()
                .baseUrl(asaasProperties.getApiUrl())
                .defaultHeader("access_token", asaasProperties.getApiKey())
                .defaultHeader("User-Agent", "Api-Igreja-Maranatha")
                .filter(errorHandlingFilter())
                .build();
    }

    private ExchangeFilterFunction errorHandlingFilter() {
        return ExchangeFilterFunction.ofResponseProcessor(clientResponse -> {
            if (!clientResponse.statusCode().isError()) {
                return Mono.just(clientResponse);
            }

            return clientResponse.bodyToMono(String.class)
                    .defaultIfEmpty("")
                    .flatMap(body -> {
                        String message = extractErrorMessage(body);

                        if (clientResponse.statusCode().is4xxClientError()) {
                            return Mono.error(new BusinessRuleException("Asaas error: " + message));
                        }

                        return Mono.error(new ExternalServiceException("Asaas service unavailable: " + message));
                    });
        });
    }

    private String extractErrorMessage(String body) {
        try {
            AsaasErrorResponse errorResponse = jsonMapper.readValue(body, AsaasErrorResponse.class);

            if (errorResponse != null && errorResponse.errors() != null && !errorResponse.errors().isEmpty()) {
                return errorResponse.errors().stream()
                        .map(it -> it.description() != null ? it.description() : "No description")
                        .collect(Collectors.joining(", "));
            }

            return "Unknown error";
        } catch (Exception e) {
            return (body != null && !body.isBlank()) ? body : "Unknown error";
        }
    }
}
