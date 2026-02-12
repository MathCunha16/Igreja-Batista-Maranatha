package br.com.maranatha.application.port.in.culto;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;

public record CreateCultoCommand(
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
