package br.com.maranatha.adapter.in.web.event;

import br.com.maranatha.adapter.in.web.event.dto.*;
import br.com.maranatha.application.exception.FileUploadException;
import br.com.maranatha.application.port.in.event.CreateEventCommand;
import br.com.maranatha.application.port.in.event.GetSpecificEventOutput;
import br.com.maranatha.application.port.in.event.UpdateEventCommand;
import br.com.maranatha.application.port.in.event.UpdateEventStatusCommand;
import br.com.maranatha.application.port.out.persistence.RegistrationRepositoryPort;
import br.com.maranatha.domain.model.Event;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Mapper(componentModel = "spring")
public abstract class EventWebMapper {

    protected RegistrationRepositoryPort registrationRepositoryPort;

    @Autowired
    public void setRegistrationRepositoryPort(RegistrationRepositoryPort registrationRepositoryPort) {
        this.registrationRepositoryPort = registrationRepositoryPort;
    }

    @Mapping(target = "hasRegistrations", expression = "java(registrationRepositoryPort.existsByEventId(event.getId()))")
    public abstract EventViewResponse toResponse(Event event);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "active", source = "request.active")
    public abstract UpdateEventStatusCommand toUpdateStatusCommand(UUID id, UpdateEventStatusRequest request);

    @Mapping(target = "hasRegistrations", expression = "java(registrationRepositoryPort.existsByEventId(output.event().getId()))")
    @Mapping(target = "id", source = "event.id")
    @Mapping(target = "title", source = "event.title")
    @Mapping(target = "slug", source = "event.slug")
    @Mapping(target = "description", source = "event.description")
    @Mapping(target = "location", source = "event.location")
    @Mapping(target = "startDate", source = "event.startDate")
    @Mapping(target = "endDate", source = "event.endDate")
    @Mapping(target = "bannerUrl", source = "event.bannerUrl")
    @Mapping(target = "active", source = "event.active")
    @Mapping(target = "createdAt", source = "event.createdAt")
    @Mapping(target = "linkedAlbumId", source = "linkedAlbumId")
    public abstract SpecificEventViewResponse toSpecificEventViewResponse(GetSpecificEventOutput output);

    public CreateEventCommand toCommand(CreateEventRequest request, MultipartFile file) {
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

    public UpdateEventCommand updateCommand(UpdateEventRequest request, UUID id, MultipartFile file) {
        try {

            boolean hasFile = file != null && !file.isEmpty();

            InputStream inputStream = hasFile ? file.getInputStream() : null;
            String contentType = hasFile ? file.getContentType() : null;
            String fileName = hasFile ? file.getOriginalFilename() : null;

            return new UpdateEventCommand(
                    id,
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
