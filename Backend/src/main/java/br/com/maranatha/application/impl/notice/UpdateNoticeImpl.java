package br.com.maranatha.application.impl.notice;

import java.time.LocalDateTime;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.notice.UpdateNoticeCommand;
import br.com.maranatha.application.port.in.notice.UpdateNoticeUseCase;
import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.domain.model.Notice;

public class UpdateNoticeImpl implements UpdateNoticeUseCase {
    private final NoticeRepositoryPort noticeRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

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

        if (command.photoInputStream() != null) {
            String fileKey = fileStorageUtil.generateUniqueFileKey(command.noticeId(), command.fileName(),
                    command.contentType());
            fileStoragePort.upload(fileKey, command.photoInputStream(), command.contentType());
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

        notice.setPublishedAt(LocalDateTime.now());
        notice.setUpdatedAt(LocalDateTime.now());
        return noticeRepositoryPort.save(notice);
    }
}
