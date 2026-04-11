package br.com.maranatha.adapter.in.web.event;

import br.com.maranatha.adapter.in.web.event.dto.CreateEventRequest;
import br.com.maranatha.adapter.in.web.event.dto.EventViewResponse;
import br.com.maranatha.application.exception.FileUploadException;
import br.com.maranatha.application.port.in.event.CreateEventCommand;
import br.com.maranatha.domain.model.Event;
import org.mapstruct.Mapper;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Mapper(componentModel = "spring")
public interface EventWebMapper {

    EventViewResponse toResponse(Event event);

    default CreateEventCommand toCommand(CreateEventRequest request, MultipartFile file) {
        try {

            boolean hasFile = file != null && !file.isEmpty();

            InputStream inputStream = hasFile ? file.getInputStream() : null;
            String contentType = hasFile ? file.getContentType() : null;
            String fileName = hasFile ? file.getOriginalFilename() : null;

            return new CreateEventCommand(
                    request.title(),
                    request.description(),
                    request.location(),
                    request.startDate(),
                    request.endDate(),
                    inputStream,
                    contentType,
                    fileName
            );

        } catch (IOException e) {
            throw new FileUploadException("Error trying to read file:", e);
        }
    }
}
