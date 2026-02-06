package br.com.maranatha.application.impl.ministry;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.ministry.CreateMinistryCommand;
import br.com.maranatha.application.port.in.ministry.CreateMinistryUseCase;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Ministry;
import br.com.maranatha.domain.model.MinistryMember;
import br.com.maranatha.domain.model.User;
import br.com.maranatha.domain.model.enums.MinistryRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.UUID;

public class CreateMinistryImpl implements CreateMinistryUseCase {

    private final MinistryRepositoryPort ministryRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    private final Logger logger = LoggerFactory.getLogger(CreateMinistryImpl.class);

    public CreateMinistryImpl(MinistryRepositoryPort ministryRepositoryPort, UserRepositoryPort userRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        this.ministryRepositoryPort = ministryRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    public Ministry execute(CreateMinistryCommand command) {

        if (!fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())) {
            throw new InvalidImageException("Invalid file type. Only images are allowed.");
        }

        if (ministryRepositoryPort.existsByName(command.name())) {
            throw new ResourceAlreadyExistsException("Ministry", "name", command.name());
        }

        String fileKey = fileStorageUtil.generateUniqueFileKey(
                "ministries",
                command.fileName(),
                command.contentType()
        );

        fileStoragePort.upload(fileKey, command.photoInputStream(), command.contentType());

        User ministryLeader = userRepositoryPort.findById(command.leaderId())
                .orElseThrow(() -> new ResourceNotFoundException("User", command.leaderId()));

        Ministry ministry = new Ministry();
        ministry.setId(UUID.randomUUID());
        ministry.setName(command.name());
        ministry.setLeaderId(ministryLeader.getId());
        ministry.setDescription(command.description());
        ministry.setImageKey(fileKey);
        ministry.setCreatedAt(LocalDateTime.now());
        ministry.setUpdatedAt(LocalDateTime.now());

        MinistryMember leaderMember = new MinistryMember();
        leaderMember.setMinistryId(ministry.getId());
        leaderMember.setUserId(ministryLeader.getId());
        leaderMember.setRole(MinistryRole.MINISTRY_LEADER);
        leaderMember.setJoinedAt(LocalDateTime.now());
        leaderMember.setUpdatedAt(LocalDateTime.now());

        ministry.addMember(leaderMember);

        try {
            return ministryRepositoryPort.save(ministry);
        } catch (Exception dbException) {
            logger.error("Error saving ministry to DB. Initiating compensation: deleting uploaded file '{}'.", fileKey);
            fileStorageUtil.deleteSilently(fileStoragePort, fileKey);
            throw dbException;
        }

    }
}
