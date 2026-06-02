package br.com.maranatha.adapter.in.web.album.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public record ImportGooglePhotosRequest(
        @NotBlank(message = "Google Photos URL is required")
        @URL(message = "Must be a valid URL")
        String googlePhotosUrl
) {
}
