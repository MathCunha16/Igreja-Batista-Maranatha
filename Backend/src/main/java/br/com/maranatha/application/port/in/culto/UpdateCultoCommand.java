package br.com.maranatha.application.port.in.culto;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UpdateCultoCommand(
        UUID id,
        String title,
        LocalDateTime date,
        String description,
        String preacherName,
        String documentUrl,
        String youtubeVideoUrl,
        InputStream photoInputStream,
        String contentType,
        String fileName,
        List<SetListItemCommand> setList
) {
}
