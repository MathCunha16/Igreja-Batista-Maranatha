package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.port.in.event.CreateEventCommand;
import br.com.maranatha.application.port.in.event.CreateEventUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.application.utils.SlugGeneratorUtil;
import br.com.maranatha.domain.model.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.UUID;

public class CreateEventImpl implements CreateEventUseCase {

    private final EventRepositoryPort eventRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;
    private final SlugGeneratorUtil slugGeneratorUtil;

    private final Logger logger = LoggerFactory.getLogger(CreateEventImpl.class);

    public CreateEventImpl(EventRepositoryPort eventRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil, SlugGeneratorUtil slugGeneratorUtil) {
        this.eventRepositoryPort = eventRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
        this.slugGeneratorUtil = slugGeneratorUtil;
    }

    @Override
    public Event execute(CreateEventCommand command) {

        String fileKey = null;
        String bannerUrl = null;

        if (command.photoInputStream() != null) {
            if (!fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())) {
                throw new InvalidImageException("Invalid file type. Only images are allowed.");
            }

            fileKey = fileStorageUtil.generateUniqueFileKey(
                    "events",
                    command.fileName(),
                    command.contentType()
            );

            fileStoragePort.upload(fileKey, command.photoInputStream(), command.contentType());
            bannerUrl = fileStorageUtil.buildPublicUrl(fileKey);
        }

        String baseSlug = slugGeneratorUtil.generateSlug(command.title());
        String slug = baseSlug;
        int count = 0;

        while (eventRepositoryPort.existsBySlug(slug)) {
            count++;
            slug = baseSlug + "-" + count;
        }

        Event event = new Event();
        event.setId(UUID.randomUUID());
        event.setTitle(command.title());
        event.setSlug(slug);
        event.setDescription(command.description());
        event.setLocation(command.location());
        event.setStartDate(command.startDate());
        event.setEndDate(command.endDate());
        event.setBannerUrl(bannerUrl);
        event.setActive(true);
        event.setCreatedAt(LocalDateTime.now());

        try {
            return eventRepositoryPort.save(event);
        } catch (Exception dbException) {
            logger.error("Error saving event to DB. Initiating compensation: deleting uploaded file '{}'.", fileKey);
            fileStorageUtil.deleteSilently(fileStoragePort, fileKey);
            throw dbException;
        }

    }
}
