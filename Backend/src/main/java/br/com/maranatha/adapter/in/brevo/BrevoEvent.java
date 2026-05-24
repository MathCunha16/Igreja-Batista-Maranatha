package br.com.maranatha.adapter.in.brevo;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum BrevoEvent {

    @JsonProperty("delivered")
    DELIVERED,

    @JsonProperty("unsubscribed")
    UNSUBSCRIBED,

    @JsonProperty("invalid_email")
    INVALID_EMAIL,

    @JsonProperty("blocked")
    BLOCKED,

    @JsonProperty("deferred")
    DEFERRED,

    @JsonProperty("hard_bounce")
    HARD_BOUNCE,

    @JsonProperty("soft_bounce")
    SOFT_BOUNCE,

}
