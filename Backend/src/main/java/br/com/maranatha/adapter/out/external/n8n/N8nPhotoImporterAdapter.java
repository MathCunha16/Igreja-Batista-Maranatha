package br.com.maranatha.adapter.out.external.n8n;

import br.com.maranatha.adapter.out.external.n8n.dto.N8nPhotoExtractRequest;
import br.com.maranatha.application.port.out.external.photo.ImportPhotosNotifierPort;
import br.com.maranatha.infrastructure.configuration.properties.N8nProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.UUID;

@Component
public class N8nPhotoImporterAdapter implements ImportPhotosNotifierPort {

    private final WebClient webClient;
    private final N8nProperties n8nProperties;

    public N8nPhotoImporterAdapter(WebClient.Builder webClientBuilder, N8nProperties n8nProperties) {
        this.webClient = webClientBuilder.build();
        this.n8nProperties = n8nProperties;
    }

    @Override
    public void notifyImport(UUID albumId, String googlePhotosUrl, UUID adminId) {
        webClient.post()
                .uri(n8nProperties.getN8nWebhookUrl() + "/webhook/photo-extract")
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(new N8nPhotoExtractRequest(albumId, googlePhotosUrl, adminId))
                .header("maranatha-api-token", n8nProperties.getN8nPhotoExtractorSecret())
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }
}
