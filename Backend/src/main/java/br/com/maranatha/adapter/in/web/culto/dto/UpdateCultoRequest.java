package br.com.maranatha.adapter.in.web.culto.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public record UpdateCultoRequest(
        String title,

        LocalDateTime date,

        @Size(min = 10, message = "description is too short")
        String description,

        String preacherName,

        @Size(min = 10, max = 255, message = "document url is too short or too big...")
        String documentUrl,

        @Size(min = 11, max = 255, message = "YouTube video url is too short or too big...")
        String youtubeVideoUrl,

        List<SetListItemRequest> setList
) {
}
