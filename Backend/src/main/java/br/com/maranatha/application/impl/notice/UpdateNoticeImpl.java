package br.com.maranatha.application.impl.notice;

import br.com.maranatha.application.exception.InvalidImageException;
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

import java.time.LocalDateTime;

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

        String oldImageKey = notice.getImageKey();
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
            if (!fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())) {
                throw new InvalidImageException("Invalid file type. Only images are allowed.");
            }
            newFileKey = fileStorageUtil.generateUniqueFileKey(
                    "notices",
                    command.fileName(),
                    command.contentType()
            );
            notice.setImageKey(newFileKey);
        }

        notice.setUpdatedAt(LocalDateTime.now());

        // Save to database first
        Notice savedNotice = noticeRepositoryPort.save(notice);

        if (command.photoInputStream() != null && newFileKey != null) {
            fileStoragePort.upload(newFileKey, command.photoInputStream(), command.contentType());

            // Only delete old image after new one is successfully uploaded
            if (oldImageKey != null && !oldImageKey.isBlank()) {
                try {
                    fileStoragePort.delete(oldImageKey);
                } catch (Exception e) {
                    logger.error("Error deleting old photo {}", oldImageKey, e);
                }
            }
        }

        return savedNotice;
    }
}
