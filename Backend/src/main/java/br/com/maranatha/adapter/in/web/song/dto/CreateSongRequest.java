package br.com.maranatha.adapter.in.web.song.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateSongRequest(
        @NotBlank(message = "Title is required")
        String title,

        @NotBlank(message = "Artist is required")
        String artist
) {
}
