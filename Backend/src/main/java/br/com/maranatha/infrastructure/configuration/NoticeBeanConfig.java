package br.com.maranatha.infrastructure.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.maranatha.application.impl.notice.CreateNoticeImpl;
import br.com.maranatha.application.impl.notice.DeleteNoticeImpl;
import br.com.maranatha.application.impl.notice.GetAllNoticeImpl;
import br.com.maranatha.application.impl.notice.UpdateNoticeImpl;
import br.com.maranatha.application.port.in.notice.CreateNoticeUseCase;
import br.com.maranatha.application.port.in.notice.DeleteNoticeUseCase;
import br.com.maranatha.application.port.in.notice.GetAllNoticeUseCase;
import br.com.maranatha.application.port.in.notice.UpdateNoticeUseCase;
import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.application.port.out.persistence.UserRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;

@Configuration
public class NoticeBeanConfig {

    @Bean
    public CreateNoticeUseCase createNoticeUseCase(NoticeRepositoryPort noticeRepositoryPort, FileStoragePort fileStoragePort, UserRepositoryPort userRepositoryPort, FileStorageUtil fileStorageUtil) {
        return new CreateNoticeImpl(noticeRepositoryPort, fileStoragePort, userRepositoryPort, fileStorageUtil);
    }

    @Bean
    public DeleteNoticeUseCase deleteNoticeUseCase(NoticeRepositoryPort noticeRepositoryPort, FileStoragePort fileStoragePort) {
        return new DeleteNoticeImpl(noticeRepositoryPort, fileStoragePort);
    }

    @Bean
    public GetAllNoticeUseCase getAllNoticeUseCase(NoticeRepositoryPort noticeRepositoryPort) {
        return new GetAllNoticeImpl(noticeRepositoryPort);
    }

    @Bean
    public UpdateNoticeUseCase updateNoticeUseCase(NoticeRepositoryPort noticeRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        return new UpdateNoticeImpl(noticeRepositoryPort, fileStoragePort, fileStorageUtil);
    }
}
