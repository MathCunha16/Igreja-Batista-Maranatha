package br.com.maranatha.application.port.in.notice;

import br.com.maranatha.domain.model.Notice;
import org.springframework.data.domain.Page;

public interface GetAllNoticeUseCase {
    Page<Notice> execute(int page, int size);
}
