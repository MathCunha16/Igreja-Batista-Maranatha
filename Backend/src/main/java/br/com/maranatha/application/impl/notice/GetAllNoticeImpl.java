package br.com.maranatha.application.impl.notice;

import java.util.List;

import br.com.maranatha.application.port.in.notice.GetAllNoticeUseCase;
import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.domain.model.Notice;

public class GetAllNoticeImpl implements GetAllNoticeUseCase {

    private final NoticeRepositoryPort noticeRepositoryPort;

    public GetAllNoticeImpl(NoticeRepositoryPort noticeRepositoryPort) {
        this.noticeRepositoryPort = noticeRepositoryPort;
    }

    @Override
    public List<Notice> execute() {
        return noticeRepositoryPort.findAll();
    }
}
