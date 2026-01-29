package br.com.maranatha.application.port.in.notice;

import java.util.List;

import br.com.maranatha.domain.model.Notice;

public interface GetAllNoticeUseCase {
    List<Notice> execute();
}
