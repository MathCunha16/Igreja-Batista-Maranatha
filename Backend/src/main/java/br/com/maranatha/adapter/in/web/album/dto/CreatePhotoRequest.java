package br.com.maranatha.adapter.in.web.album.dto;

import jakarta.validation.constraints.Size;

public record CreatePhotoRequest(
        @Size(max = 254, message = "Caption must be less than 254 characters")
        String caption
) {
}
