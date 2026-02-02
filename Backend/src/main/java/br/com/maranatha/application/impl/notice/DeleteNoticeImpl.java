package br.com.maranatha.application.impl.notice;

import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.notice.DeleteNoticeCommand;
import br.com.maranatha.application.port.in.notice.DeleteNoticeUseCase;
import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.domain.model.Notice;
import org.springframework.transaction.annotation.Transactional;

public class DeleteNoticeImpl implements DeleteNoticeUseCase {

    private final NoticeRepositoryPort noticeRepositoryPort;
    private final FileStoragePort fileStoragePort;

    public DeleteNoticeImpl(NoticeRepositoryPort noticeRepositoryPort, FileStoragePort fileStoragePort) {
        this.noticeRepositoryPort = noticeRepositoryPort;
        this.fileStoragePort = fileStoragePort;
    }

    @Override
    @Transactional
    public void execute(DeleteNoticeCommand command) {
        Notice notice = noticeRepositoryPort.findById(command.noticeId())
                .orElseThrow(() -> new ResourceNotFoundException("Notice", command.noticeId()));

         String imageKey = notice.getImageKey();
        if (imageKey != null && !imageKey.isBlank()) {
            fileStoragePort.delete(imageKey);
        }
        
        noticeRepositoryPort.deleteById(command.noticeId());
    }

}
