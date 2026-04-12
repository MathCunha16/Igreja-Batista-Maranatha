package br.com.maranatha.application.impl.event;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.event.UpdateEventCommand;
import br.com.maranatha.application.port.in.event.UpdateEventUseCase;
import br.com.maranatha.application.port.out.persistence.EventRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.application.utils.SlugGeneratorUtil;
import br.com.maranatha.domain.model.Event;
import org.slf4j.Logger;

import java.time.LocalDateTime;

public class UpdateEventImpl implements UpdateEventUseCase {

    private final EventRepositoryPort eventRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;
    private final SlugGeneratorUtil slugGeneratorUtil;

    private final Logger logger = org.slf4j.LoggerFactory.getLogger(UpdateEventImpl.class);

    public UpdateEventImpl(EventRepositoryPort eventRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil, SlugGeneratorUtil slugGeneratorUtil) {
        this.eventRepositoryPort = eventRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
        this.slugGeneratorUtil = slugGeneratorUtil;
    }

    @Override
    public Event execute(UpdateEventCommand command) {

        Event event = eventRepositoryPort.findById(command.id())
                .orElseThrow(() -> new ResourceNotFoundException("Event", command.id()));

        String oldImageKey = (event.getBannerUrl() != null) ? fileStorageUtil.extractFileKeyFromUrl(event.getBannerUrl()) : null;
        String newFileKey = null;

        if (command.photoInputStream() != null) {
            if (!fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())) {
                throw new InvalidImageException("Invalid file type. Only images are allowed.");
            }

            newFileKey = fileStorageUtil.generateUniqueFileKey(
                    "events",
                    command.fileName(),
                    command.contentType()
            );

            fileStoragePort.upload(newFileKey, command.photoInputStream(), command.contentType());
            event.setBannerUrl(fileStorageUtil.buildPublicUrl(newFileKey));
        }

        // Only update slug if title changed
        if (command.title() != null && !command.title().equalsIgnoreCase(event.getTitle())) {
            String baseSlug = slugGeneratorUtil.generateSlug(command.title());
            String slug = baseSlug;
            int count = 0;

            while (!slug.equals(event.getSlug()) && eventRepositoryPort.existsBySlug(slug)) {
                count++;
                slug = baseSlug + "-" + count;
            }
            event.setSlug(slug);
            event.setTitle(command.title());
        }

        if (command.description() != null) event.setDescription(command.description());
        if (command.location() != null) event.setLocation(command.location());
        if (command.startDate() != null) event.setStartDate(command.startDate());
        if (command.endDate() != null) event.setEndDate(command.endDate());
        
        event.setUpdatedAt(LocalDateTime.now());

        try {
            Event savedEvent = eventRepositoryPort.save(event);

            // If we have a new image and an old one exists, delete the old one
            if (newFileKey != null && oldImageKey != null) {
                fileStorageUtil.deleteSilently(fileStoragePort, oldImageKey);
            }

            return savedEvent;
        } catch (Exception dbException) {
            if (newFileKey != null) {
                logger.error("Error updating event in DB. Compensating: deleting NEW file '{}'.", newFileKey);
                fileStorageUtil.deleteSilently(fileStoragePort, newFileKey);
            }
            throw dbException;
        }

    }
}
