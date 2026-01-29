package br.com.maranatha.adapter.out.persistence.notice;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.domain.model.Notice;

@Component
public class NoticePersistenceAdapter implements NoticeRepositoryPort {
    
    private final SpringDataNoticeRepository springDataNoticeRepository;
    private final NoticeMapper noticeMapper;

    public NoticePersistenceAdapter(SpringDataNoticeRepository springDataNoticeRepository, NoticeMapper noticeMapper) {
        this.springDataNoticeRepository = springDataNoticeRepository;
        this.noticeMapper = noticeMapper;
    }

    @Override
    public Notice save(Notice notice) {
        NoticeEntity entity = noticeMapper.toEntity(notice);
        NoticeEntity savedEntity = springDataNoticeRepository.save(entity);
        return noticeMapper.toDomain(savedEntity);
    }
    @Override
    public Optional<Notice> findById(UUID id) {
        return springDataNoticeRepository.findById(id).map(noticeMapper::toDomain);
    }
    @Override
    public List<Notice> findAll() {
        return springDataNoticeRepository.findAll().stream().map(noticeMapper::toDomain).collect(Collectors.toList());
    }
    @Override
    public void deleteById(UUID id) {
        springDataNoticeRepository.deleteById(id);
    }

    
}
