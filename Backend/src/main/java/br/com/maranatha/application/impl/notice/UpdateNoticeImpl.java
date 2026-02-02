package br.com.maranatha.application.impl.notice;

import java.time.LocalDateTime;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.notice.UpdateNoticeCommand;
import br.com.maranatha.application.port.in.notice.UpdateNoticeUseCase;
import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Notice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

public class UpdateNoticeImpl implements UpdateNoticeUseCase {
    private final NoticeRepositoryPort noticeRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    private static final Logger logger = LoggerFactory.getLogger(UpdateNoticeImpl.class);

    public UpdateNoticeImpl(NoticeRepositoryPort noticeRepositoryPort, FileStoragePort fileStoragePort,
            FileStorageUtil fileStorageUtil) {
        this.noticeRepositoryPort = noticeRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    @Transactional
    public Notice execute(UpdateNoticeCommand command) {
        Notice notice = noticeRepositoryPort.findById(command.noticeId())
                .orElseThrow(() -> new ResourceNotFoundException("Notice", command.noticeId()));

        String oldImageUrl = notice.getImageUrl();
        String newFileKey = null;

        // Update notice fields
        if (command.title() != null) {
            notice.setTitle(command.title());
        }

        if (command.content() != null) {
            notice.setContent(command.content());
        }

        if (command.isHighlighted() != null) {
            notice.setIsHighlighted(command.isHighlighted());
        }

        // Prepare new image key if uploading
        if (command.photoInputStream() != null) {
            newFileKey = fileStorageUtil.generateUniqueFileKey(
                    "notices",
                    command.fileName(),
                    command.contentType()
            );
            notice.setImageUrl(newFileKey);
        }

        notice.setUpdatedAt(LocalDateTime.now());

        // Save to database first
        Notice savedNotice = noticeRepositoryPort.save(notice);

        // After successful database save, handle file operations
        // Note: If file upload fails, the adapter throws FileUploadException (RuntimeException),
        // causing Spring's @Transactional to automatically roll back the database changes.
        // Known limitation: If upload succeeds but transaction fails to commit afterwards,
        // the file will be orphaned in storage. For production, consider implementing
        // TransactionSynchronization to clean up uploaded files on rollback.
        if (command.photoInputStream() != null && newFileKey != null) {
            fileStoragePort.upload(newFileKey, command.photoInputStream(), command.contentType());

            // Only delete old image after new one is successfully uploaded
            if (oldImageUrl != null && !oldImageUrl.isBlank()) {
                try {
                    fileStoragePort.delete(oldImageUrl);
                } catch (Exception e) {
                    logger.error("Error deleting old photo {}", oldImageUrl, e);
                    // Don't throw exception here, new image is already uploaded
                }
            }
        }

        return savedNotice;
    }
}
