package br.com.maranatha.application.port.in.notice;

import br.com.maranatha.domain.model.Notice;

public interface CreateNoticeUseCase {
    Notice execute(CreateNoticeCommand command);
}
