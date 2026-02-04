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
    public Notice execute(UpdateNoticeCommand command) {

        Notice notice = noticeRepositoryPort.findById(command.noticeId())
                .orElseThrow(() -> new ResourceNotFoundException("Notice", command.noticeId()));

        String oldImageKey = notice.getImageKey();
        String newFileKey = null;

        if (command.photoInputStream() != null) {
            if (!fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())) {
                throw new InvalidImageException("Invalid file type. Only images are allowed.");
            }

            newFileKey = fileStorageUtil.generateUniqueFileKey(
                    "notices",
                    command.fileName(),
                    command.contentType()
            );

            fileStoragePort.upload(newFileKey, command.photoInputStream(), command.contentType());

            notice.setImageKey(newFileKey);
        }

        if (command.title() != null) notice.setTitle(command.title());
        if (command.content() != null) notice.setContent(command.content());
        if (command.isHighlighted() != null) notice.setIsHighlighted(command.isHighlighted());

        notice.setUpdatedAt(LocalDateTime.now());

        try {
            Notice savedNotice = noticeRepositoryPort.save(notice);

            if (newFileKey != null && oldImageKey != null && !oldImageKey.equals(newFileKey)) {
                fileStorageUtil.deleteSilently(fileStoragePort, oldImageKey);
            }

            return savedNotice;

        } catch (Exception dbException) {
            if (newFileKey != null) {
                logger.error("Error updating notice in DB. Compensating: deleting NEW file {}", newFileKey);
                fileStorageUtil.deleteSilently(fileStoragePort, newFileKey);
            }
            throw dbException;
        }
    }
}
