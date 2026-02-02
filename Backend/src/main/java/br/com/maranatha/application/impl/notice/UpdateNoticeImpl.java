package br.com.maranatha.application.impl.notice;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;

import br.com.maranatha.application.exception.FileUploadException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.notice.UpdateNoticeCommand;
import br.com.maranatha.application.port.in.notice.UpdateNoticeUseCase;
import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Notice;
import org.slf4j.Logger;
import org.springframework.transaction.annotation.Transactional;

public class UpdateNoticeImpl implements UpdateNoticeUseCase {
    private final NoticeRepositoryPort noticeRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    private final Logger logger = org.slf4j.LoggerFactory.getLogger(UpdateNoticeImpl.class);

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

        if (command.photoInputStream() != null) {
            if (notice.getImageUrl() != null && !notice.getImageUrl().isBlank()) {
                try {
                    fileStoragePort.delete(notice.getImageUrl());
                } catch (Exception e) {
                    logger.error("Error deleting old photo {}", notice.getImageUrl(), e);
                    throw new FileUploadException("Error deleting old photo");
                }
            }

            String fileKey = fileStorageUtil.generateUniqueFileKey(
                    "notices",
                    command.fileName(),
                    command.contentType()
            );

            try (InputStream inputStream = command.photoInputStream()) {
                fileStoragePort.upload(fileKey, inputStream, command.contentType());
            } catch (IOException e) {
                throw new FileUploadException("Error uploading new photo: " + e.getMessage());
            }

            notice.setImageUrl(fileKey);
        }

        if (command.title() != null) {
            notice.setTitle(command.title());
        }

        if (command.content() != null) {
            notice.setContent(command.content());
        }

        if (command.isHighlighted() != null) {
            notice.setIsHighlighted(command.isHighlighted());
        }

        notice.setUpdatedAt(LocalDateTime.now());

        return noticeRepositoryPort.save(notice);
    }
}
