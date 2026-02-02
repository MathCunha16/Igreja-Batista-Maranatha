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
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

public class CreateNoticeImpl implements CreateNoticeUseCase {

    private final NoticeRepositoryPort noticeRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final UserRepositoryPort userRepositoryPort;
    private final FileStorageUtil fileStorageUtil;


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

        if (!fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())) {
            throw new InvalidImageException("Invalid file type. Only images are allowed.");
        }

        String fileKey = fileStorageUtil.generateUniqueFileKey(
                "notices",
                command.fileName(),
                command.contentType()
        );

        Notice notice = new Notice();
        notice.setId(UUID.randomUUID());
        notice.setTitle(command.title());
        notice.setContent(command.content());
        notice.setImageKey(fileKey); // Store the generated key
        notice.setIsHighlighted(command.isHighlighted());
        notice.setPublishedAt(LocalDateTime.now());
        notice.setCreatedBy(user);
        notice.setCreatedAt(LocalDateTime.now());
        notice.setUpdatedAt(LocalDateTime.now());

        // Save to database first
        Notice savedNotice = noticeRepositoryPort.save(notice);

        fileStoragePort.upload(fileKey, command.photoInputStream(), command.contentType());

        return savedNotice;
    }
}
