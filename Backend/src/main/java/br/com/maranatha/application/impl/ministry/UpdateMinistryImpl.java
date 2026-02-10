package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.UpdateMinistryCommand;
import br.com.maranatha.application.port.in.ministry.UpdateMinistryUseCase;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Ministry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

public class UpdateMinistryImpl implements UpdateMinistryUseCase {

    private final MinistryRepositoryPort ministryRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    private final Logger logger = LoggerFactory.getLogger(UpdateMinistryImpl.class);

    public UpdateMinistryImpl(MinistryRepositoryPort ministryRepositoryPort, UserRepositoryPort userRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        this.ministryRepositoryPort = ministryRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    public Ministry execute(UpdateMinistryCommand command) {
        Ministry ministry = ministryRepositoryPort.findById(command.ministryId())
                .orElseThrow(() -> new ResourceNotFoundException("Ministry", command.ministryId()));

        String oldImageKey = ministry.getImageKey();
        updateMinistryDetails(ministry, command);

        String newFileKey = uploadNewImage(command);
        if (newFileKey != null) {
            ministry.setImageKey(newFileKey);
        }

        ministry.setUpdatedAt(LocalDateTime.now());

        return saveWithCompensation(ministry, oldImageKey, newFileKey);
    }

    // --- Helper methods ---

    private void updateMinistryDetails(Ministry ministry, UpdateMinistryCommand command) {
        if (command.name() != null && !command.name().equals(ministry.getName())) {
            if (ministryRepositoryPort.existsByName(command.name())) {
                throw new ResourceAlreadyExistsException("Ministry", "name", command.name());
            }
            ministry.setName(command.name());
        }

        if (command.leaderId() != null && !command.leaderId().equals(ministry.getLeaderId())) {
            if (!userRepositoryPort.existsById(command.leaderId())) {
                throw new ResourceNotFoundException("User", command.leaderId());
            }
            ministry.setLeaderId(command.leaderId());
        }

        if (command.description() != null) {
            ministry.setDescription(command.description());
        }
    }

    private String uploadNewImage(UpdateMinistryCommand command) {
        if (command.photoInputStream() == null) {
            return null;
        }

        if (command.fileName() == null || command.fileName().isBlank()
                || command.contentType() == null || command.contentType().isBlank()) {
            throw new InvalidImageException("Missing image metadata: fileName and contentType are required when uploading an image.");
        }

        if (!fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())) {
            throw new InvalidImageException("Invalid file type. Only images are allowed.");
        }

        String newFileKey = fileStorageUtil.generateUniqueFileKey(
                "ministries",
                command.fileName(),
                command.contentType()
        );

        fileStoragePort.upload(newFileKey, command.photoInputStream(), command.contentType());
        return newFileKey;
    }

    private Ministry saveWithCompensation(Ministry ministry, String oldImageKey, String newFileKey) {
        try {
            Ministry savedMinistry = ministryRepositoryPort.save(ministry);

            if (newFileKey != null && oldImageKey != null && !oldImageKey.equals(newFileKey)) {
                fileStorageUtil.deleteSilently(fileStoragePort, oldImageKey);
            }

            return savedMinistry;

        } catch (Exception dbException) {
            if (newFileKey != null) {
                logger.error("Error updating ministry in DB. Compensating: deleting NEW file {}", newFileKey);
                fileStorageUtil.deleteSilently(fileStoragePort, newFileKey);
            }
            throw dbException;
        }
    }
}