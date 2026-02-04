package br.com.maranatha.application.impl.notice;

import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.notice.CreateNoticeCommand;
import br.com.maranatha.application.port.in.notice.CreateNoticeUseCase;
import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Notice;
import br.com.maranatha.domain.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.UUID;

public class CreateNoticeImpl implements CreateNoticeUseCase {

    private final NoticeRepositoryPort noticeRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final UserRepositoryPort userRepositoryPort;
    private final FileStorageUtil fileStorageUtil;

    private final Logger logger = LoggerFactory.getLogger(CreateNoticeImpl.class);


    public CreateNoticeImpl(NoticeRepositoryPort noticeRepositoryPort, FileStoragePort fileStoragePort,
            UserRepositoryPort userRepositoryPort, FileStorageUtil fileStorageUtil) {
        this.noticeRepositoryPort = noticeRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.userRepositoryPort = userRepositoryPort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    public Notice execute(CreateNoticeCommand command) {

        User user = userRepositoryPort.findById(command.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User", command.userId()));

        if (!fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())) {
            throw new InvalidImageException("Invalid file type. Only images are allowed.");
        }

        String fileKey = fileStorageUtil.generateUniqueFileKey(
                "notices",
                command.fileName(),
                command.contentType()
        );

        fileStoragePort.upload(fileKey, command.photoInputStream(), command.contentType());

        Notice notice = new Notice();
        notice.setId(UUID.randomUUID());
        notice.setTitle(command.title());
        notice.setContent(command.content());
        notice.setImageKey(fileKey);
        notice.setIsHighlighted(command.isHighlighted());
        notice.setPublishedAt(LocalDateTime.now());
        notice.setCreatedBy(user);
        notice.setCreatedAt(LocalDateTime.now());
        notice.setUpdatedAt(LocalDateTime.now());

        try {
            return noticeRepositoryPort.save(notice);
        } catch (Exception dbException) {
            logger.error("Error saving notice to DB. Initiating compensation: deleting uploaded file '{}'.", fileKey);
            fileStorageUtil.deleteSilently(fileStoragePort ,fileKey);
            throw dbException;
        }
    }
}
