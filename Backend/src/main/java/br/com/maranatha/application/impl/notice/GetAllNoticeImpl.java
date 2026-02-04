package br.com.maranatha.application.impl.notice;

import br.com.maranatha.application.port.in.notice.GetAllNoticeUseCase;
import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.domain.model.Notice;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public class GetAllNoticeImpl implements GetAllNoticeUseCase {

    private final NoticeRepositoryPort noticeRepositoryPort;

    public GetAllNoticeImpl(NoticeRepositoryPort noticeRepositoryPort) {
        this.noticeRepositoryPort = noticeRepositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Notice> execute(int page, int size) {
        return noticeRepositoryPort.findAll(page, size);
    }
}
