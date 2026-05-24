package br.com.maranatha.adapter.in.brevo.dto;

import br.com.maranatha.adapter.in.brevo.BrevoEvent;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BrevoWebhookRequest(
        BrevoEvent event,

        @JsonProperty("message-id")
        String messageId,

        @JsonProperty("X-Mailin-custom")
        String xMailinCustom
) {}
