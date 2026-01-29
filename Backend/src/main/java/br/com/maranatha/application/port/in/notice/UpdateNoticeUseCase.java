package br.com.maranatha.application.port.in.notice;

import br.com.maranatha.domain.model.Notice;

public interface UpdateNoticeUseCase {
    Notice execute(UpdateNoticeCommand command);
}
