package br.com.maranatha.adapter.out.persistence.ministry;

import br.com.maranatha.adapter.in.web.UrlMapperConfig;
import br.com.maranatha.application.port.in.ministry.MinistryMemberOutput;
import br.com.maranatha.application.port.out.persistence.MinistryRepositoryPort;
import br.com.maranatha.domain.model.Ministry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class MinistryPersistenceAdapter implements MinistryRepositoryPort {

    private final SpringDataMinistryRepository springDataMinistryRepository;
    private final MinistryMapper mapper;
    private final UrlMapperConfig urlMapperConfig;

    public MinistryPersistenceAdapter(
            SpringDataMinistryRepository springDataMinistryRepository,
            MinistryMapper mapper,
            UrlMapperConfig urlMapperConfig
    ) {
        this.springDataMinistryRepository = springDataMinistryRepository;
        this.mapper = mapper;
        this.urlMapperConfig = urlMapperConfig;
    }

    @Override
    public Ministry save(Ministry ministry) {
        MinistryEntity entity = mapper.toEntity(ministry);
        MinistryEntity savedEntity = springDataMinistryRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Ministry> findById(UUID id) {
        return springDataMinistryRepository.findByIdWithMembers(id).map(mapper::toDomain);
    }

    @Override
    public Page<Ministry> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<MinistryEntity> entities = springDataMinistryRepository.findAll(pageable);
        return entities.map(mapper::toDomain);
    }

    @Override
    public Page<Ministry> findByMemberUserId(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<MinistryEntity> entities = springDataMinistryRepository.findByMemberUserId(userId, pageable);
        return entities.map(mapper::toDomain);
    }

    @Override
    public Page<MinistryMemberOutput> findMembersByMinistryId(UUID ministryId, int page, int size) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.asc("role")
                )
        );
        return springDataMinistryRepository.findMembersByMinistryId(ministryId, pageable)
                .map(member -> new MinistryMemberOutput(
                        member.userId(),
                        member.fullName(),
                        urlMapperConfig.getFullUrl(member.profileImageUrl()),
                        member.role(),
                        member.joinedAt()
                ));
    }

    @Override
    public void deleteById(UUID id) {
        springDataMinistryRepository.deleteById(id);
    }

    @Override
    public boolean existsByName(String name) {
        return springDataMinistryRepository.existsByName(name);
    }

    @Override
    public boolean existsById(UUID id) {
        return springDataMinistryRepository.existsById(id);
    }
}
