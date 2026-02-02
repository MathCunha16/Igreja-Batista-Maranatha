package br.com.maranatha.application.impl.notice;

import java.time.LocalDateTime;
import java.util.UUID;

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
import org.springframework.transaction.annotation.Transactional;

public class CreateNoticeImpl implements CreateNoticeUseCase {

    private final NoticeRepositoryPort noticeRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final UserRepositoryPort userRepositoryPort;
    private final FileStorageUtil fileStorageUtil;

    private static final Logger logger = LoggerFactory.getLogger(CreateNoticeImpl.class);

    public CreateNoticeImpl(NoticeRepositoryPort noticeRepositoryPort, FileStoragePort fileStoragePort,
            UserRepositoryPort userRepositoryPort, FileStorageUtil fileStorageUtil) {
        this.noticeRepositoryPort = noticeRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.userRepositoryPort = userRepositoryPort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    @Transactional
    public Notice execute(CreateNoticeCommand command) {

        User user = userRepositoryPort.findById(command.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User", command.userId()));

        String fileKey = fileStorageUtil.generateUniqueFileKey(
                "notices",
                command.fileName(),
                command.contentType()
        );

        Notice notice = new Notice();
        notice.setId(UUID.randomUUID());
        notice.setTitle(command.title());
        notice.setContent(command.content());
        notice.setImageUrl(fileKey); // Store the generated key
        notice.setIsHighlighted(command.isHighlighted());
        notice.setPublishedAt(LocalDateTime.now());
        notice.setCreatedBy(user);
        notice.setCreatedAt(LocalDateTime.now());
        notice.setUpdatedAt(LocalDateTime.now());

        // Save to database first
        Notice savedNotice = noticeRepositoryPort.save(notice);

        // Upload file after successful database save
        // Note: If upload fails, the adapter throws FileUploadException (RuntimeException),
        // causing Spring's @Transactional to automatically roll back the database changes.
        // Known limitation: If upload succeeds but transaction fails to commit afterwards,
        // the file will be orphaned in storage. For production, consider implementing
        // TransactionSynchronization to clean up uploaded files on rollback.
        fileStoragePort.upload(fileKey, command.photoInputStream(), command.contentType());

        return savedNotice;
    }
}
