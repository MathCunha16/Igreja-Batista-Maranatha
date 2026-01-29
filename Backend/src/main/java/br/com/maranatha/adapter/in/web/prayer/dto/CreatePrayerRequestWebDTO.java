package br.com.maranatha.adapter.in.web.prayer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreatePrayerRequestWebDTO(

        @Schema(description = "The content of the prayer request.", example = "I ask for prayer for my health and my family.")
        @NotBlank(message = "Text is required")
        @Size(min = 10, max = 800, message = "Text must be between 10 and 800 characters.")
        String text,

        @Schema(description = "If true, hides the author's name from the public feed (administrators can still see the identity if available).", example = "false")
        @NotNull(message = "Anonymous info is required")
        Boolean isAnonymous,

        @Schema(description = "If true, the request will not appear in the public feed, only for pastors and intercessors.", example = "true")
        @NotNull(message = "Private info is required")
        Boolean isPrivate,

        @Schema(description = "Name of the guest author. This field is ignored if the user is authenticated.", example = "John Doe (Guest)")
        @Size(max = 100, message = "Name is too large. Max 100 characters")
        @JsonProperty("guestName") // Maps the JSON "guestName" to the Java "authorName". More readable for front
        String authorName
) {
}
