package br.com.maranatha.adapter.out.persistence.notice;

import br.com.maranatha.application.port.out.persistence.NoticeRepositoryPort;
import br.com.maranatha.domain.model.Notice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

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
    public Page<Notice> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("isHighlighted"),
                        Sort.Order.desc("createdAt")
                )
        );
        Page<NoticeEntity> entities = springDataNoticeRepository.findAll(pageable);
        return entities.map(noticeMapper::toDomain);
    }
    @Override
    public void deleteById(UUID id) {
        springDataNoticeRepository.deleteById(id);
    }

    
}
