package br.com.maranatha.adapter.out.persistence.billing;

import br.com.maranatha.adapter.out.persistence.event.registration.RegistrationEntity;
import br.com.maranatha.application.port.out.persistence.BillingRepositoryPort;
import br.com.maranatha.domain.model.Billing;
import br.com.maranatha.domain.model.enums.BillingStatus;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class BillingPersistenceAdapter implements BillingRepositoryPort {

    private final SpringDataBillingRepository springDataBillingRepository;
    private final BillingMapper mapper;
    private final EntityManager entityManager;

    public BillingPersistenceAdapter(SpringDataBillingRepository springDataBillingRepository,
                                     BillingMapper mapper,
                                     EntityManager entityManager) {
        this.springDataBillingRepository = springDataBillingRepository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    public Billing save(Billing billing) {
        BillingEntity entity = mapper.toEntity(billing);
        RegistrationEntity registrationReference = entityManager.getReference(RegistrationEntity.class, billing.getRegistrationId());
        entity.setRegistration(registrationReference);
        entity = springDataBillingRepository.save(entity);
        return mapper.toDomain(entity);
    }

    @Override
    public void flush() {
        entityManager.flush();
    }


    @Override
    public Optional<Billing> findById(UUID id) {
        Optional<BillingEntity> entity = springDataBillingRepository.findById(id);
        return entity.map(mapper::toDomain);
    }

    @Override
    public Optional<Billing> findByRegistrationId(UUID registrationId) {
        Optional<BillingEntity> entity = springDataBillingRepository.findByRegistration_Id(registrationId);
        return entity.map(mapper::toDomain);
    }

    @Override
    public Optional<Billing> findByExternalTransactionId(String externalTransactionId) {
        Optional<BillingEntity> entity = springDataBillingRepository.findByExternalTransactionId(externalTransactionId);
        return entity.map(mapper::toDomain);
    }

    @Override
    public Optional<Billing> findByIdAndUserId(UUID id, UUID userId) {
        Optional<BillingEntity> entity = springDataBillingRepository.findByIdAndRegistration_User_Id(id, userId);
        return entity.map(mapper::toDomain);
    }

    @Override
    public List<Billing> findAllByStatus(BillingStatus status) {
        List<BillingEntity> billings = springDataBillingRepository.findAllByStatus(status);
        return billings.stream().map(mapper::toDomain).toList();
    }

    @Override
    public Page<Billing> findAllByUserId(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BillingEntity> billingEntities = springDataBillingRepository.findAllByRegistration_User_Id(userId, pageable);
        return billingEntities.map(mapper::toDomain);
    }

    @Override
    public List<Billing> findAllByRegistrationIds(List<UUID> registrationIds) {
        return springDataBillingRepository.findAllByRegistration_IdIn(registrationIds)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(UUID id) {
        return springDataBillingRepository.existsById(id);
    }
}
